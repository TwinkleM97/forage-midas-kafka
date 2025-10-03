package com.jpmc.midascore.component;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;
import com.jpmc.midascore.foundation.Transaction;

@Component
public class TransactionListener {
//    private static int count = 0;
//
//    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-group", containerFactory = "kafkaListenerContainerFactory")
//    public void listen(Transaction transaction) {
//        count++;
//        System.out.println("Received Transaction: " + transaction);
//        System.out.println("Amount: " + transaction.getAmount());
//
//        if (count == 4) {
//            System.out.println("🟢 Collected 4 transactions.");
//        }
//  TaskTwoTests  }

    private final TransactionService transactionService;

    public TransactionListener(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    @KafkaListener(topics = "${general.kafka-topic}", groupId = "midas-core")
    public void listen(Transaction transaction) {
        transactionService.processTransaction(transaction);
    }
}


