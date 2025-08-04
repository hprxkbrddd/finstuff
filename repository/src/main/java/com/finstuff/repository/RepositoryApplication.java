package com.finstuff.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.rabbit.core.RabbitAdmin;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class RepositoryApplication {

	@Autowired
	private RabbitAdmin rabbitAdmin;

	// Initial queues
	@Autowired
	private Queue secRepAcNewQueue;
	@Autowired
	private Queue secRepAcTitleUpdQueue;
	@Autowired
	private Queue secRepAcDelQueue;
	@Autowired
	private Queue secRepTrNewQueue;
	@Autowired
	private Queue secRepTrTitleUpdQueue;
	@Autowired
	private Queue secRepTrAmntUpdQueue;
	@Autowired
	private Queue secRepTrDelQueue;

	// Response queues
	@Autowired
	private Queue repSecAcNewQueue;
	@Autowired
	private Queue repSecAcTitleUpdQueue;
	@Autowired
	private Queue repSecAcDelQueue;
	@Autowired
	private Queue repSecTrNewQueue;
	@Autowired
	private Queue repSecTrTitleUpdQueue;
	@Autowired
	private Queue repSecTrAmntUpdQueue;
	@Autowired
	private Queue repSecTrDelQueue;

	@PostConstruct
	public void declareQueues() {
		// Declare account initial queues
		rabbitAdmin.declareQueue(secRepAcNewQueue);
		rabbitAdmin.declareQueue(secRepAcTitleUpdQueue);
		rabbitAdmin.declareQueue(secRepAcDelQueue);

		// Declare transaction initial queues
		rabbitAdmin.declareQueue(secRepTrNewQueue);
		rabbitAdmin.declareQueue(secRepTrTitleUpdQueue);
		rabbitAdmin.declareQueue(secRepTrAmntUpdQueue);
		rabbitAdmin.declareQueue(secRepTrDelQueue);

		// Declare account response queues
		rabbitAdmin.declareQueue(repSecAcNewQueue);
		rabbitAdmin.declareQueue(repSecAcTitleUpdQueue);
		rabbitAdmin.declareQueue(repSecAcDelQueue);

		// Declare transaction response queues
		rabbitAdmin.declareQueue(repSecTrNewQueue);
		rabbitAdmin.declareQueue(repSecTrTitleUpdQueue);
		rabbitAdmin.declareQueue(repSecTrAmntUpdQueue);
		rabbitAdmin.declareQueue(repSecTrDelQueue);
	}
	public static void main(String[] args) {
		SpringApplication.run(RepositoryApplication.class, args);
	}

}
