package com.finstuff.repository.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.connection.CachingConnectionFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * <hr>
 * <h1>RabbitMQ Configuration</h1>
 * This configuration file:
 * <ul>
 *     <li>configures RabbitTemplate bean</li>
 *     <li>makes connection </li>
 *     <li>sets JSON message converter</li>
 *     <li>provides queues and exchanges through bean methods</li>
 *     <li>binds queues to exchanges with routing keys</li>
 * </ul>
 */
@Configuration
public class RabbitMQConfig {

    /**
     * <hr>
     * <h2>Connection data</h2>
     * Stored in application.yml, assigned through @Value annotation
     */
    @Value("${spring.rabbitmq.host}")
    private String host;
    @Value("${spring.rabbitmq.port}")
    private int port;
    @Value("${spring.rabbitmq.username}")
    private String username;
    @Value("${spring.rabbitmq.password}")
    private String password;

    /**
     * <hr>
     * <h2>Exchanges names</h2>
     * Exchange determines which queue group the message will be sent to <hr>
     * <i>(if message is sent to account exchange, the account entity will be changed)</i>
     * <ul>
     *     <li>{@code accExchange} - exchange for messages relating to <b>accounts</b></li>
     *     <li>{@code transExchange} - exchange for messages relating to <b>transactions</b></li>
     * </ul>
     */
    @Value("${rabbitmq.acc.exchange}")
    private String accExchange;
    @Value("${rabbitmq.trans.exchange}")
    private String transExchange;

    /**
     * <hr>
     * <h2>Account initial queue names</h2>
     * Names of queues relating to accounts. Each queue represents its own method. <hr>
     * <u>Direction:</u> <br>
     * <i>Security service -> Repository service</i>
     * <ul>
     *     <li>{@code secRepAcNewQueue} - queue to send a <b>new</b> account creation message</li>
     *     <li>{@code secRepAcTitleUpdQueue} - queue to send account's <b>title</b> update message</li>
     *     <li>{@code secRepAcNewQueue} - queue to send account <b>deletion</b> message</li>
     * </ul>
     */
    @Value("${rabbitmq.acc.queue.sec-rep.new}")
    private String secRepAcNewQueue;
    @Value("${rabbitmq.acc.queue.sec-rep.title-upd}")
    private String secRepAcTitleUpdQueue;
    @Value("${rabbitmq.acc.queue.sec-rep.del}")
    private String secRepAcDelQueue;

    /**
     * <hr>
     * <h2>Account response queue names</h2>
     * Names of queues relating to accounts. Each queue represents its own response handler method <hr>
     * <u>Direction:</u> <br>
     * <i>Repository service -> Security service</i>
     * <ul>
     *     <li>{@code repSecAcNewQueue} - queue to receive a response to <b>new</b> account creation message</li>
     *     <li>{@code repSecAcTitleUpdQueue} - queue to receive a response to account's <b>title</b> update message</li>
     *     <li>{@code repSecAcDelQueue} - queue to receive a response to account <b>deletion</b> message</li>
     * </ul>
     */
    @Value("${rabbitmq.acc.queue.rep-sec.new}")
    private String repSecAcNewQueue;
    @Value("${rabbitmq.acc.queue.rep-sec.title-upd}")
    private String repSecAcTitleUpdQueue;
    @Value("${rabbitmq.acc.queue.rep-sec.del}")
    private String repSecAcDelQueue;

    /**
     * <hr>
     * <h2>Transaction initial queue names</h2>
     * Names of queues relating to transactions. Each queue represents its own method. <hr>
     * <u>Direction:</u> <br>
     * <i>Security service -> Repository service</i>
     * <ul>
     *     <li>{@code secRepTrNewQueue} - queue to send a <b>new</b> transaction creation message</li>
     *     <li>{@code secRepTrTitleUpdQueue} - queue to send transaction's <b>title</b> update message</li>
     *     <li>{@code secRepTrAmntUpdQueue} - queue to send transaction's <b>amount</b> update message</li>
     *     <li>{@code secRepTrDelQueue} - queue to send transaction <b>deletion</b> message</li>
     * </ul>
     */
    @Value("${rabbitmq.trans.queue.sec-rep.new}")
    private String secRepTrNewQueue;
    @Value("${rabbitmq.trans.queue.sec-rep.title-upd}")
    private String secRepTrTitleUpdQueue;
    @Value("${rabbitmq.trans.queue.sec-rep.amnt-upd}")
    private String secRepTrAmntUpdQueue;
    @Value("${rabbitmq.trans.queue.sec-rep.del}")
    private String secRepTrDelQueue;

    /**
     * <hr>
     * <h2>Transaction response queue names</h2>
     * Names of queues relating to transactions. Each queue represents its own response handler method <hr>
     * <u>Direction:</u> <br>
     * <i>Repository service -> Security service</i>
     * <ul>
     *     <li>{@code repSecTrNewQueue} - queue to receive a response to <b>new</b> transaction creation message</li>
     *     <li>{@code repSecTrTitleUpdQueue} - queue to receive a response to transaction's <b>title</b> update message</li>
     *     <li>{@code repSecTrAmntUpdQueue} - queue to receive a response to transaction's <b>amount</b> update message</li>
     *     <li>{@code repSecTrDelQueue} - queue to receive a response to transaction <b>deletion</b> message</li>
     * </ul>
     */
    @Value("${rabbitmq.trans.queue.rep-sec.new}")
    private String repSecTrNewQueue;
    @Value("${rabbitmq.trans.queue.rep-sec.title-upd}")
    private String repSecTrTitleUpdQueue;
    @Value("${rabbitmq.trans.queue.rep-sec.amnt-upd}")
    private String repSecTrAmntUpdQueue;
    @Value("${rabbitmq.trans.queue.rep-sec.del}")
    private String repSecTrDelQueue;

    /**
     * <hr>
     * <h2>Initial routing keys</h2>
     * These keys represent operations, which can be performed with entities. They are used to send initial messages <hr>
     * e.g. {@code accExchange} + {@code rkNewInit} = <b>order to create a new account</b>
     * <ul>
     *      <li>{@code rkNewInit} - routing key to send an entity <b>creation</b> message</li>
     *      <li>{@code rkTitleUpdInit} - routing key to send an entity <b>title update</b>  message</li>
     *      <li>{@code rkAmntUpdInit} - routing key to send an entity <b>amount update</b> message</li>
     *      <li>{@code rkDelInit} - routing key to send an entity <b>deletion</b> message</li>
     * </ul>
     */
    @Value("${rabbitmq.routing-key.sec-rep.new}")
    private String rkNewInit;
    @Value("${rabbitmq.routing-key.sec-rep.title-upd}")
    private String rkTitleUpdInit;
    @Value("${rabbitmq.routing-key.sec-rep.amnt-upd}")
    private String rkAmntUpdInit;
    @Value("${rabbitmq.routing-key.sec-rep.del}")
    private String rkDelInit;

    /**
     * <hr>
     * <h2>Response routing keys</h2>
     * These keys represent responses to completed operations. These are used to send initial messages <hr>
     * e.g. {@code accExchange} + {@code rkNewResp} = <b>response to account creation message with result of operation execution</b>
     * <ul>
     *      <li>{@code rkNewResp} - routing key to send response to the entity <b>creation</b> message</li>
     *      <li>{@code rkTitleUpdResp} - routing key to send response to the entity <b>title update</b>  message</li>
     *      <li>{@code rkAmntUpdResp} - routing key to send response to the entity <b>amount update</b> message</li>
     *      <li>{@code rkDelResp} - routing key to send response to the entity <b>deletion</b> message</li>
     * </ul>
     */
    @Value("${rabbitmq.routing-key.rep-sec.new}")
    private String rkNewResp;
    @Value("${rabbitmq.routing-key.rep-sec.title-upd}")
    private String rkTitleUpdResp;
    @Value("${rabbitmq.routing-key.rep-sec.amnt-upd}")
    private String rkAmntUpdResp;
    @Value("${rabbitmq.routing-key.rep-sec.del}")
    private String rkDelResp;

    // EXCHANGES BEANS

    /**
     * <hr>
     * <h2>Account exchange</h2>
     * Bean method to return account exchange <hr>
     * {@code accExchange} - name of the exchange for <b>account</b> related messages <hr>
     * <u>Bound with queues:</u>
     * <ul>
     *      <li>{@code secRepAcNewQueue} - queue to send a <b>new</b> account creation message</li>
     *      <li>{@code secRepAcTitleUpdQueue} - queue to send account's <b>title</b> update message</li>
     *      <li>{@code secRepAcNewQueue} - queue to send account <b>deletion</b> message</li>
     *      <li>{@code repSecAcNewQueue} - queue to receive a response to <b>new</b> account creation message</li>
     *      <li>{@code repSecAcTitleUpdQueue} - queue to receive a response to account's <b>title</b> update message</li>
     *      <li>{@code repSecAcDelQueue} - queue to receive a response to account <b>deletion</b> message</li>
     * </ul>
     *
     * @return account exchange
     */
    @Bean
    public TopicExchange accExchange() {
        return new TopicExchange(accExchange);
    }

    /**
     * <hr>
     * <h2>Transaction exchange</h2>
     * Bean method to return transaction exchange <hr>
     * {@code transExchange} - name of the exchange for <b>transaction</b> related messages <hr>
     * <u>Bound with queues:</u>
     * <ul>
     *     <li>{@code secRepTrNewQueue} - queue to send a <b>new</b> transaction creation message</li>
     *     <li>{@code secRepTrTitleUpdQueue} - queue to send transaction's <b>title</b> update message</li>
     *     <li>{@code secRepTrAmntUpdQueue} - queue to send transaction's <b>amount</b> update message</li>
     *     <li>{@code secRepTrDelQueue} - queue to send transaction <b>deletion</b> message</li>
     *     <li>{@code repSecTrNewQueue} - queue to receive a response to <b>new</b> transaction creation message</li>
     *     <li>{@code repSecTrTitleUpdQueue} - queue to receive a response to transaction's <b>title</b> update message</li>
     *     <li>{@code repSecTrAmntUpdQueue} - queue to receive a response to transaction's <b>amount</b> update message</li>
     *     <li>{@code repSecTrDelQueue} - queue to receive a response to transaction <b>deletion</b> message</li>
     * </ul>
     *
     * @return transaction exchange
     */
    @Bean
    public TopicExchange transExchange() {
        return new TopicExchange(transExchange);
    }

    // ACCOUNT INITIAL QUEUES BEANS

    /**
     * <hr>
     * <h2>Account "create" queue</h2>
     * <h3>Initial</h3>
     * Bean method to access queue for <b>creation</b> of new accounts <hr>
     * <u>Direction:</u> <br>
     * <i>Security service -> Repository service</i> <hr>
     * {@code secRepAcNewQueue} - name of the queue storing account <b>creation</b> messages
     *
     * @return non durable queue for creating accounts
     */
    @Bean
    public Queue secRepAcNewQueue() {
        return new Queue(secRepAcNewQueue, false);
    }

    /**
     * <hr>
     * <h2>Account "title update" queue</h2>
     * <h3>Initial</h3>
     * Bean method to access queue for <b>updating title</b> of accounts <hr>
     * <u>Direction:</u> <br>
     * <i>Security service -> Repository service</i> <hr>
     * {@code secRepAcNewQueue} - name of the queue storing <b>title update</b> account messages
     *
     * @return non durable queue for updating accounts' title
     */
    @Bean
    public Queue secRepAcTitleUpdQueue() {
        return new Queue(secRepAcTitleUpdQueue, false);
    }

    /**
     * <hr>
     * <h2>Account "delete" queue</h2>
     * <h3>Initial</h3>
     * Bean method to access queue for <b>deletion</b> of accounts <hr>
     * <u>Direction:</u> <br>
     * <i>Security service -> Repository service</i> <hr>
     * {@code secRepAcDelQueue} - name of the queue storing <b>delete</b> account messages
     *
     * @return non durable queue for deleting accounts
     */
    @Bean
    public Queue secRepAcDelQueue() {
        return new Queue(secRepAcDelQueue, false);
    }

    // ACCOUNT RESPONSE QUEUE BEANS

    /**
     * <hr>
     * <h2>Account "create" queue</h2>
     * <h3>Response</h3>
     * Bean method to access queue, handling account <b>creation</b> response <hr>
     * <u>Direction:</u> <br>
     * <i>Repository service -> Security service</i> <hr>
     * {@code repSecAcNewQueue} - name of the queue storing responses to account <b>creation</b> messages
     *
     * @return non durable queue responses to creating accounts messages
     */
    @Bean
    public Queue repSecAcNewQueue() {
        return new Queue(repSecAcNewQueue, false);
    }

    /**
     * <hr>
     * <h2>Account "title update" queue</h2>
     * <h3>Response</h3>
     * Bean method to access queue, handling account <b>title update</b> response <hr>
     * <u>Direction:</u> <br>
     * <i>Repository service -> Security service</i> <hr>
     * {@code repSecAcTitleUpdQueue} - name of the queue storing responses to account <b>title update</b> messages
     *
     * @return non durable queue responses to title update messages
     */
    @Bean
    public Queue repSecAcTitleUpdQueue() {
        return new Queue(repSecAcTitleUpdQueue, false);
    }

    /**
     * <hr>
     * <h2>Account "delete" queue</h2>
     * <h3>Response</h3>
     * Bean method to access queue, handling account <b>deletion</b> response <hr>
     * <u>Direction:</u> <br>
     * <i>Repository service -> Security service</i> <hr>
     * {@code repSecAcDelQueue} - name of the queue storing responses to account <b>deletion</b> messages
     *
     * @return non durable queue responses to deleting accounts messages
     */
    @Bean
    public Queue repSecAcDelQueue() {
        return new Queue(repSecAcDelQueue, false);
    }

    // TRANSACTION INITIAL QUEUES BEANS

    /**
     * <hr>
     * <h2>Transaction "create" queue</h2>
     * <h3>Initial</h3>
     * Bean method to access queue for <b>creation</b> of new transactions <hr>
     * <u>Direction:</u> <br>
     * <i>Security service -> Repository service</i> <hr>
     * {@code secRepTrNewQueue} - name of the queue storing transaction <b>creation</b> messages
     *
     * @return non durable queue for creating transactions
     */
    @Bean
    public Queue secRepTrNewQueue() {
        return new Queue(secRepTrNewQueue, false);
    }

    /**
     * <hr>
     * <h2>Transaction "title update" queue</h2>
     * <h3>Initial</h3>
     * Bean method to access queue for <b>updating title</b> of transactions <hr>
     * <u>Direction:</u> <br>
     * <i>Security service -> Repository service</i> <hr>
     * {@code secRepTrTitleUpdQueue} - name of the queue storing <b>title update</b> transaction messages
     *
     * @return non durable queue for updating transactions' title
     */
    @Bean
    public Queue secRepTrTitleUpdQueue() {
        return new Queue(secRepTrTitleUpdQueue, false);
    }

    /**
     * <hr>
     * <h2>Transaction "amount update" queue</h2>
     * <h3>Initial</h3>
     * Bean method to access queue for <b>updating amount</b> of transactions <hr>
     * <u>Direction:</u> <br>
     * <i>Security service -> Repository service</i> <hr>
     * {@code secRepTrAmntUpdQueue} - name of the queue storing <b>amount update</b> transaction messages
     *
     * @return non durable queue for updating transactions' amount
     */
    @Bean
    public Queue secRepTrAmntUpdQueue() {
        return new Queue(secRepTrAmntUpdQueue, false);
    }

    /**
     * <hr>
     * <h2>Transaction "delete" queue</h2>
     * <h3>Initial</h3>
     * Bean method to access queue for <b>deletion</b> of transactions <hr>
     * <u>Direction:</u> <br>
     * <i>Security service -> Repository service</i> <hr>
     * {@code secRepTrDelQueue} - name of the queue storing <b>delete</b> transaction messages
     *
     * @return non durable queue for deleting transactions
     */
    @Bean
    public Queue secRepTrDelQueue() {
        return new Queue(secRepTrDelQueue, false);
    }

    // TRANSACTION RESPONSE QUEUE BEANS

    /**
     * <hr>
     * <h2>Transaction "create" queue</h2>
     * <h3>Response</h3>
     * Bean method to access queue, handling transaction <b>creation</b> response <hr>
     * <u>Direction:</u> <br>
     * <i>Repository service -> Security service</i> <hr>
     * {@code repSecTrNewQueue} - name of the queue storing responses to transaction <b>creation</b> messages
     *
     * @return non durable queue responses to creating accounts messages
     */
    @Bean
    public Queue repSecTrNewQueue() {
        return new Queue(repSecTrNewQueue, false);
    }

    /**
     * <hr>
     * <h2>Transaction "title update" queue</h2>
     * <h3>Response</h3>
     * Bean method to access queue, handling transaction <b>title update</b> response <hr>
     * <u>Direction:</u> <br>
     * <i>Repository service -> Security service</i> <hr>
     * {@code repSecTrTitleUpdQueue} - name of the queue storing responses to transaction <b>title update</b> messages
     *
     * @return non durable queue responses to title update transaction messages
     */
    @Bean
    public Queue repSecTrTitleUpdQueue() {
        return new Queue(repSecTrTitleUpdQueue, false);
    }

    /**
     * <hr>
     * <h2>Transaction "amount update" queue</h2>
     * <h3>Response</h3>
     * Bean method to access queue, handling transaction <b>amount update</b> response <hr>
     * <u>Direction:</u> <br>
     * <i>Repository service -> Security service</i> <hr>
     * {@code repSecTrAmntUpdQueue} - name of the queue storing responses to transaction <b>amount update</b> messages
     *
     * @return non durable queue responses to amount update transaction messages
     */
    @Bean
    public Queue repSecTrAmntUpdQueue() {
        return new Queue(repSecTrAmntUpdQueue, false);
    }

    /**
     * <hr>
     * <h2>Transaction "delete" queue</h2>
     * <h3>Response</h3>
     * Bean method to access queue, handling transaction <b>deletion</b> response <hr>
     * <u>Direction:</u> <br>
     * <i>Repository service -> Security service</i> <hr>
     * {@code repSecTrDelQueue} - name of the queue storing responses to transaction <b>deletion</b> messages
     *
     * @return non durable queue responses to deleting transaction messages
     */
    @Bean
    public Queue repSecTrDelQueue() {
        return new Queue(repSecTrDelQueue, false);
    }

    // ACCOUNT INITIAL BINDINGS

    /**
     * <hr>
     * <h2>Account "create" binding</h2>
     * <h3>Initial</h3>
     * Bean method which binds account initial 'create' queue to suitable exchange with a suitable initial routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code accExchange}->-{@code rkNewInit}->-{@code secRepAcNewQueue}
     */
    @Bean
    public Binding secRepAcNewBinding() {
        return BindingBuilder.bind(secRepAcNewQueue()).to(accExchange()).with(rkNewInit);
    }

    /**
     * <hr>
     * <h2>Account "title update" binding</h2>
     * <h3>Initial</h3>
     * Bean method which binds account initial 'title update' queue to suitable exchange with a suitable initial routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code accExchange}->-{@code rkTitleUpdInit}->-{@code secRepAcTitleUpdQueue}
     */
    @Bean
    public Binding secRepAcTitleUpdBinding() {
        return BindingBuilder.bind(secRepAcTitleUpdQueue()).to(accExchange()).with(rkTitleUpdInit);
    }

    /**
     * <hr>
     * <h2>Account "delete" binding</h2>
     * <h3>Initial</h3>
     * Bean method which binds account initial 'delete' queue to suitable exchange with a suitable initial routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code accExchange}->-{@code rkDelInit}->-{@code secRepAcDelQueue}
     */
    @Bean
    public Binding secRepAcDelBinding() {
        return BindingBuilder.bind(secRepAcDelQueue()).to(accExchange()).with(rkDelInit);
    }

    // ACCOUNT RESPONSE BINDINGS

    /**
     * <hr>
     * <h2>Account "create" binding</h2>
     * <h3>Response</h3>
     * Bean method which binds account response 'create' queue to suitable exchange with a suitable response routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code accExchange}->-{@code rkNewInit}->-{@code repSecAcNewQueue}
     */
    @Bean
    Binding repSecAcNewResBinding() {
        return BindingBuilder.bind(repSecAcNewQueue()).to(accExchange()).with(rkNewResp);
    }

    /**
     * <hr>
     * <h2>Account "title update" binding</h2>
     * <h3>Response</h3>
     * Bean method which binds account response 'title update' queue to suitable exchange with a suitable response routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code accExchange}->-{@code rkTitleUpdResp}->-{@code repSecAcTitleUpdQueue}
     */
    @Bean
    Binding repSecAcTitleUpdResBinding() {
        return BindingBuilder.bind(repSecAcTitleUpdQueue()).to(accExchange()).with(rkTitleUpdResp);
    }

    /**
     * <hr>
     * <h2>Account "delete" binding</h2>
     * <h3>Response</h3>
     * Bean method which binds account response 'delete' queue to suitable exchange with a suitable response routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code accExchange}->-{@code rkDelResp}->-{@code repSecAcDelQueue}
     */
    @Bean
    Binding repSecAcDelResBinding() {
        return BindingBuilder.bind(repSecAcDelQueue()).to(accExchange()).with(rkDelResp);
    }

    // TRANSACTION INITIAL BINDINGS

    /**
     * <hr>
     * <h2>Transaction "create" binding</h2>
     * <h3>Initial</h3>
     * Bean method which binds transaction initial 'create' queue to suitable exchange with a suitable initial routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code transExchange}->-{@code rkNewInit}->-{@code secRepTrNewQueue}
     */
    @Bean
    public Binding secRepTrNewBinding() {
        return BindingBuilder.bind(secRepTrNewQueue()).to(transExchange()).with(rkNewInit);
    }

    /**
     * <hr>
     * <h2>Transaction "title update" binding</h2>
     * <h3>Initial</h3>
     * Bean method which binds transaction initial 'title update' queue to suitable exchange with a suitable initial routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code transExchange}->-{@code rkTitleUpdInit}->-{@code secRepTrTitleUpdQueue}
     */
    @Bean
    public Binding secRepTrTitleUpdBinding() {
        return BindingBuilder.bind(secRepTrTitleUpdQueue()).to(transExchange()).with(rkTitleUpdInit);
    }

    /**
     * <hr>
     * <h2>Transaction "amount update" binding</h2>
     * <h3>Initial</h3>
     * Bean method which binds transaction initial 'amount update' queue to suitable exchange with a suitable initial routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code transExchange}->-{@code rkAmntUpdInit}->-{@code secRepTrAmntUpdQueue}
     */
    @Bean
    public Binding secRepTrAmntUpdBinding() {
        return BindingBuilder.bind(secRepTrAmntUpdQueue()).to(transExchange()).with(rkAmntUpdInit);
    }

    /**
     * <hr>
     * <h2>Transaction "delete" binding</h2>
     * <h3>Initial</h3>
     * Bean method which binds transaction initial 'delete' queue to suitable exchange with a suitable initial routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code transExchange}->-{@code rkDelInit}->-{@code secRepTrDelQueue}
     */
    @Bean
    public Binding secRepTrDelBinding() {
        return BindingBuilder.bind(secRepTrDelQueue()).to(transExchange()).with(rkDelInit);
    }

    // TRANSACTION RESPONSE BINDINGS

    /**
     * <hr>
     * <h2>Transaction "create" binding</h2>
     * <h3>Response</h3>
     * Bean method which binds transaction response 'create' queue to suitable exchange with a suitable response routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code transExchange}->-{@code rkNewInit}->-{@code repSecTrNewQueue}
     */
    @Bean
    Binding repSecTrNewResBinding() {
        return BindingBuilder.bind(repSecTrNewQueue()).to(transExchange()).with(rkNewResp);
    }

    /**
     * <hr>
     * <h2>Transaction "title update" binding</h2>
     * <h3>Response</h3>
     * Bean method which binds transaction response 'title update' queue to suitable exchange with a suitable response routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code transExchange}->-{@code rkTitleUpdResp}->-{@code repSecTrTitleUpdQueue}
     */
    @Bean
    Binding repSecTrTitleUpdResBinding() {
        return BindingBuilder.bind(repSecTrTitleUpdQueue()).to(transExchange()).with(rkTitleUpdResp);
    }

    /**
     * <hr>
     * <h2>Transaction "amount update" binding</h2>
     * <h3>Response</h3>
     * Bean method which binds transaction response 'amount update' queue to suitable exchange with a suitable response routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code transExchange}->-{@code rkAmntUpdResp}->-{@code repSecTrAmntUpdQueue}
     */
    @Bean
    Binding repSecTrAmntUpdResBinding() {
        return BindingBuilder.bind(repSecTrAmntUpdQueue()).to(transExchange()).with(rkAmntUpdResp);
    }

    /**
     * <hr>
     * <h2>Transaction "delete" binding</h2>
     * <h3>Response</h3>
     * Bean method which binds transaction response 'delete' queue to suitable exchange with a suitable response routing key <hr>
     * Plans following message route: <br>
     * {@code message}->-{@code transExchange}->-{@code rkDelResp}->-{@code repSecTrDelQueue}
     */
    @Bean
    Binding repSecTrDelResBinding() {
        return BindingBuilder.bind(repSecTrDelQueue()).to(transExchange()).with(rkDelResp);
    }

    // OTHER BEANS

    /**
     * <hr>
     * <h2>Connection factory bean</h2>
     * Configures RabbitMQ connection factory to configure {@link RabbitAdmin} and {@link RabbitTemplate} <br>
     * Sets connection parameters ({@code host}, {@code port}, {@code username}, {@code password})
     * @return configured {@link CachingConnectionFactory}
     */
    @Bean
    public CachingConnectionFactory connectionFactory() {
        CachingConnectionFactory connectionFactory = new CachingConnectionFactory(host);
        connectionFactory.setUsername(username);
        connectionFactory.setPassword(password);
        connectionFactory.setPort(port);
        return connectionFactory;
    }

    /** <hr>
     * <h2>Rabbit admin bean</h2>
     * Declares {@link RabbitAdmin} bean to declare queues before every application startup
     * @param connectionFactory configured connection factory
     * @return configured {@link RabbitAdmin}
     */
    @Bean
    public RabbitAdmin rabbitAdmin(ConnectionFactory connectionFactory) {
        return new RabbitAdmin(connectionFactory);
    }

    /**<hr>
     * <h2>Message converter bean</h2>
     * Declares {@link MessageConverter} bean to configure {@link RabbitTemplate}, so it can handle JSON's
     * @return {@link Jackson2JsonMessageConverter}
     */
    @Bean
    public MessageConverter jsonMessageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    /** <hr>
     * <h2>Rabbit template bean</h2>
     * Configures {@link RabbitTemplate} to send messages to queues <br>
     * Sets reply timeout and message converter
     * @param connectionFactory configured bean
     * @param messageConverter configured bean
     * @return configured {@link RabbitTemplate}
     */
    @Bean
    public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory,
                                         MessageConverter messageConverter) {
        RabbitTemplate template = new RabbitTemplate(connectionFactory);
        template.setReplyTimeout(60000);
        template.setMessageConverter(messageConverter);
        return template;
    }
}
