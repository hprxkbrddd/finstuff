package com.finstuff.security2.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.finstuff.security2.component.JWTDecoder;
import com.finstuff.security2.config.RabbitMQConfig;
import com.finstuff.security2.dto.AccountEnlargedDTO;
import com.finstuff.security2.dto.NewAccountDTO;
import com.finstuff.security2.dto.TitleUpdateDTO;
import com.finstuff.security2.dto.UserAccountsDTO;
import com.finstuff.security2.exception.exceptions.AccountNotFoundException;
import com.finstuff.security2.exception.exceptions.ServiceUnavailableException;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Mono;

import java.util.Map;

/**
 * <hr>
 * <h1>Account service</h1>
 * <h4>
 * Service for sending messages to repository service through <b>REST</b> (for reading) and <b>RabbitMQ</b> (for other requests)
 * </h4>
 * <p>
 * <b>REST</b> is used for reading to make a <i>'request-response'</i> interaction with another service,
 * because the main purpose of this kind of request is <u>to consume data right now, not sometime later</u>.
 * </p>
 * <p>
 * Despite that other requests like creating, updating, deleting entities are handled by <b>RabbitMQ</b>.
 * It is so, because there is <u>no need</u> for the sender <u>to receive response's body straight after these requests</u>.
 * Sender just has to be sure that its messages will be delivered, which RabbitMQ is responsible for.
 * </p>
 */
@Service
@RequiredArgsConstructor
public class AccountService {

    @Value("${url.repository}")
    private String repositoryURL;

    private static final Logger log = LoggerFactory.getLogger(AccountService.class);
    private WebClient webClient;
    private final JWTDecoder decoder = new JWTDecoder();
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private RabbitTemplate rabbitTemplate;

    /**
     * <hr>
     * <h2>Safe URI's</h2>
     * Used by {@link UriComponentsBuilder} to build safe URIs with URL injections protection
     */
    private static final String ACCOUNTS_OF_USER = "/get-by-owner/{userId}";
    private static final String ACCOUNT_BY_ID = "/get-by-id/{id}";

    @PostConstruct
    public void init() {
        this.webClient = WebClient.builder()
                .baseUrl(repositoryURL)
                .build();
    }

    /**
     * <hr>
     * <h2>Account exchange name</h2>
     *
     * @see RabbitMQConfig#accExchange()
     */
    @Value("${rabbitmq.acc.exchange}")
    private String accExchange;

    /**
     * <hr>
     * <h4>Routing key for 'create account' queue</h4>
     * Initial
     *
     * @see RabbitMQConfig#secRepAcNewBinding()
     */
    @Value("${rabbitmq.routing-key.sec-rep.new}")
    private String rkNewInit;

    /**
     * <hr>
     * <h4>Routing key for 'update title' queue</h4>
     * Initial
     *
     * @see RabbitMQConfig#secRepAcTitleUpdBinding()
     */
    @Value("${rabbitmq.routing-key.sec-rep.title-upd}")
    private String rkUpdTitleInit;

    /**
     * <hr>
     * <h4>Routing key for 'delete account' queue</h4>
     * Initial
     *
     * @see RabbitMQConfig#secRepAcDelBinding()
     */
    @Value("${rabbitmq.routing-key.sec-rep.del}")
    private String rkDelInit;

    // RuntimeException

    /**
     * <hr>
     * <h2>Get token owner</h2>
     * <p>
     * Uses {@link JWTDecoder} instance to decode the token and extract its subject, which is its owner's username.
     * Called nowhere else but within this class, so made it private.
     * </p>
     *
     * @param token JWT to handle
     * @return subject of JWT (owner's name)
     */
    private String extractSubject(String token) {
        Map<String, Object> claims = decoder.jwtDecoder().decode(token).getClaims();
        return claims.get("sub").toString();
    }

    /**
     * <hr>
     * <h2>Get all accounts</h2>
     * <p>
     * Makes GET request through {@link WebClient} and receives data about all accounts stored in database.
     * Must be accessible only by admin.
     * </p>
     *
     * @return {@link UserAccountsDTO} with all accounts in database wrapped in {@link Mono}
     */
    public Mono<UserAccountsDTO> getAll() {
        return webClient.get()
                .uri("/all")
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, response ->
                        Mono.error(new AccountNotFoundException("Wrong credentials"))
                )
                .onStatus(HttpStatusCode::is5xxServerError, repsponse ->
                        Mono.error(new ServiceUnavailableException("Repository service ran into internal error")))
                .bodyToMono(UserAccountsDTO.class);
    }

    /**
     * <hr>
     * <h2>Get account by id</h2>
     * <p>
     * Makes GET request through {@link WebClient} and receives data about account with provided id.
     * </p>
     * <p>
     * Uses {@code ACCOUNT_BY_ID} constant to create safe URI
     * </p>
     *
     * @param id id of the account of interest
     * @return {@link AccountEnlargedDTO} of an account with provided id wrapped in {@link Mono}
     */
    public Mono<AccountEnlargedDTO> getById(String id) {
        String uri = UriComponentsBuilder
                .fromPath(ACCOUNT_BY_ID)
                .buildAndExpand(id)
                .toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .onStatus(status ->
                                status.equals(HttpStatus.NOT_FOUND),
                        response ->
                                Mono.error(new AccountNotFoundException("Account-id:" + id + " is not found"))
                )
                .onStatus(HttpStatusCode::is5xxServerError, response ->
                        Mono.error(new ServiceUnavailableException("Repository service ran into internal error")))
                .bodyToMono(AccountEnlargedDTO.class);
    }

    /**
     * <hr>
     * <h2>Get account of user</h2>
     * <p>
     * Makes GET request through {@link WebClient} and receives data about accounts of user, who JWT belongs to.
     * Calls method to parse JWT and the result is passed to repository service.
     * </p>
     * <p>
     * Uses {@code ACCOUNTS_OF_USER} constant to create safe URI
     * </p>
     *
     * @param token JWT of the user
     * @return {@link UserAccountsDTO} of the JWT owner wrapped in {@link Mono}
     */
    public Mono<UserAccountsDTO> getAccounts(String token) {
        String userId = extractSubject(token);
        String uri = UriComponentsBuilder
                .fromPath(ACCOUNTS_OF_USER)
                .buildAndExpand(userId)
                .toUriString();
        return webClient.get()
                .uri(uri)
                .retrieve()
                .onStatus(status -> status.equals(HttpStatus.NOT_FOUND), response ->
                        Mono.error(new AccountNotFoundException("User-id:" + userId + " is not found"))
                )
                .onStatus(HttpStatusCode::is5xxServerError, response ->
                        Mono.error(new ServiceUnavailableException("Repository service ran into internal error")))
                .bodyToMono(UserAccountsDTO.class);
    }

    /**
     * <hr>
     * <h2>Create an account</h2>
     * <p>
     * Send message through {@link RabbitTemplate} to the {@code accExchange} with {@code rkNewInit} in order to create a new account.
     * Forms {@link NewAccountDTO} and sets it as a message body.
     * </p>
     *
     * @param token source of the owner
     * @param title how new account will be entitled
     * @throws JsonProcessingException logging request body so exception can occur
     */
    public void create(String token, String title) throws JsonProcessingException {
        log.info("\n!\nSending account ADD message\n!");
        NewAccountDTO dto = new NewAccountDTO(title, extractSubject(token));
        rabbitTemplate.convertAndSend( // AmqpException, AmqpConnectException, AmqpIOException, RabbitConnectException
                accExchange,
                rkNewInit,
                dto
        );
        log.info("\n!\nAccount ADD message sent\n!{}!", objectMapper.writeValueAsString(dto));
    }

    /**
     * <hr>
     * <h1>Update title of the account</h1>
     * <p>
     * Send message through {@link RabbitTemplate} to the {@code accExchange} with {@code rkUpdTitleInit} in order to update account's title.
     * Sets {@link TitleUpdateDTO} as a message body.
     * </p>
     *
     * @param dto record with {@code accountId} and {@code title} fields, which stand for <b>account id</b> and <b>new title for this account</b>.
     * @throws JsonProcessingException logging request body so exception can occur
     */
    public void updateTitle(TitleUpdateDTO dto) throws JsonProcessingException {
        log.info("\n!\nSending account TITLE UPDATE message\n!");
        rabbitTemplate.convertAndSend( // AmqpException, AmqpConnectException, AmqpIOException, RabbitConnectException
                accExchange,
                rkUpdTitleInit,
                dto
        );
        log.info("\n!\nAccount TITLE UPDATE message sent\n!{}!", objectMapper.writeValueAsString(dto));
    }

    /**
     * <hr>
     * <h2>Delete an account</h2>
     * <p>
     * Send message through {@link RabbitTemplate} to the {@code accExchange} with {@code rkDelInit} in order to delete an account.
     * Sends {@code accountId} as plain text in body.
     * </p>
     *
     * @param accountId id of the account which has to be deleted
     */
    public void delete(String accountId) {
        log.info("\n!\nSending account DELETE message\n!");
        rabbitTemplate.convertAndSend( // AmqpException, AmqpConnectException, AmqpIOException, RabbitConnectException
                accExchange,
                rkDelInit,
                accountId
        );
        log.info("\n!\nAccount DELETE message sent\n!{}!", accountId);
    }
}
