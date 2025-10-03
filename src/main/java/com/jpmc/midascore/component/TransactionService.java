package com.jpmc.midascore.component;

import com.jpmc.midascore.entity.TransactionRecord;
import com.jpmc.midascore.entity.UserRecord;
import com.jpmc.midascore.foundation.Transaction;
import com.jpmc.midascore.repository.TransactionRepository;
import com.jpmc.midascore.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.Optional;

@Service
public class TransactionService {

    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final RestTemplate restTemplate;

    public TransactionService(UserRepository userRepository,
                              TransactionRepository transactionRepository) {
        this.userRepository = userRepository;
        this.transactionRepository = transactionRepository;
        this.restTemplate = new RestTemplate(); // simple for now
    }

    public void processTransaction(Transaction transaction) {
        Optional<UserRecord> senderOpt = userRepository.findById(Long.valueOf(transaction.getSenderId()));
        Optional<UserRecord> recipientOpt = userRepository.findById(Long.valueOf(transaction.getRecipientId()));

        if (senderOpt.isPresent() && recipientOpt.isPresent()) {
            UserRecord sender = senderOpt.get();
            UserRecord recipient = recipientOpt.get();

            float amount = transaction.getAmount();

            if (sender.getBalance() >= amount) {
                // ✅ Step 1: Fetch incentive from external API
                String url = "http://localhost:8080/incentive";
                Incentive incentive = restTemplate.postForObject(url, transaction, Incentive.class);
                float incentiveAmount = (incentive != null) ? incentive.getAmount() : 0;

                // ✅ Step 2: Update balances
                sender.setBalance(sender.getBalance() - amount);
                recipient.setBalance(recipient.getBalance() + amount + incentiveAmount);

                userRepository.save(sender);
                userRepository.save(recipient);

                // ✅ Step 3: Save transaction record (with incentive info)
                TransactionRecord record = new TransactionRecord(sender, recipient, amount, incentiveAmount);
                transactionRepository.save(record);

                System.out.println(" Transaction processed with incentive: " + incentiveAmount);
            } else {
                System.out.println(" Transaction rejected: insufficient balance for sender ID " + sender.getId());
            }
        } else {
            System.out.println(" Transaction rejected: invalid sender or recipient ID");
        }
    }

    // ✅ inner DTO class (or put it in its own file under entity/foundation)
    static class Incentive {
        private float amount;

        public float getAmount() {
            return amount;
        }

        public void setAmount(float amount) {
            this.amount = amount;
        }
    }
}
