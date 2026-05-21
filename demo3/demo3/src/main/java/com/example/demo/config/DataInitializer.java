package com.example.demo.config;

import com.example.demo.model.*;
import com.example.demo.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import java.math.BigDecimal;

@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private PosteRepository posteRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private TitleRepository titleRepository;

    @Autowired
    private ContractRepository contractRepository;

    @Autowired
    private EmployeRepository employeRepository;

    @Override
    public void run(String... args) throws Exception {

        System.out.println("=== НАЧАЛО ЗАГРУЗКИ ДАННЫХ ===");
//
//
//        if (posteRepository.count() == 0) {
//            Poste admin = new Poste("Администратор", new BigDecimal("150000"));
//            Poste manager = new Poste("Менеджер", new BigDecimal("100000"));
//            Poste user = new Poste("Пользователь", new BigDecimal("50000"));
//
//            posteRepository.save(admin);
//            posteRepository.save(manager);
//            posteRepository.save(user);
//
//            System.out.println("Добавлено должностей: " + posteRepository.count());
//        }
//
//        // ===== 2. Аккаунты (Accounts) =====
//        if (accountRepository.count() == 0) {
//            Poste adminPoste = posteRepository.findByTitle("Администратор").orElse(null);
//            Poste managerPoste = posteRepository.findByTitle("Менеджер").orElse(null);
//            Poste userPoste = posteRepository.findByTitle("Пользователь").orElse(null);
//
//            if (adminPoste != null) {
//                Account account1 = new Account("admin", new BigDecimal("123456"), adminPoste);
//                Account account2 = new Account("manager", new BigDecimal("123456"), managerPoste);
//                Account account3 = new Account("user", new BigDecimal("123456"), userPoste);
//
//                accountRepository.save(account1);
//                accountRepository.save(account2);
//                accountRepository.save(account3);
//
//                System.out.println(" Добавлено аккаунтов: " + accountRepository.count());
//            }
//        }
//
//        // ===== 3. Клиенты (Clients) =====
//        if (clientRepository.count() == 0) {
//            Client client1 = new Client();
//            client1.setFullName("Иван Петров");
//            client1.setPhoneNumber("+7-999-123-4567");
//            client1.setEmail("ivan@mail.ru");
//            client1.setAddress("Москва, ул. Ленина 1");
//
//            Client client2 = new Client();
//            client2.setFullName("Мария Сидорова");
//            client2.setPhoneNumber("+7-999-234-5678");
//            client2.setEmail("maria@mail.ru");
//            client2.setAddress("СПб, Невский пр. 10");
//
//            Client client3 = new Client();
//            client3.setFullName("Алексей Иванов");
//            client3.setPhoneNumber("+7-999-345-6789");
//            client3.setEmail("alex@mail.ru");
//            client3.setAddress("Казань, ул. Баумана 5");
//
//            clientRepository.save(client1);
//            clientRepository.save(client2);
//            clientRepository.save(client3);
//
//            System.out.println("Добавлено клиентов: " + clientRepository.count());
//        }
//
//        // ===== 4. Услуги (Titles) =====
//        if (titleRepository.count() == 0) {
//            Title title1 = new Title();
//            title1.setService("Консультация");
//
//            Title title2 = new Title();
//            title2.setService("Разработка сайта");
//
//
//            Title title3 = new Title();
//            title3.setService("SEO продвижение");
//            titleRepository.save(title1);
//            titleRepository.save(title2);
//            titleRepository.save(title3);
//
//            System.out.println("Добавлено услуг: " + titleRepository.count());
//        }
//
//        // ===== 5. Контракты (Contracts) =====
//        if (contractRepository.count() == 0) {
//            Contract contract1 = new Contract();
//            contract1.setKeyInterest(15);
//            contract1.setTerm(12);
//            contract1.setAmount(new BigDecimal("100000"));
//
//            Contract contract2 = new Contract();
//            contract2.setKeyInterest(13);
//            contract2.setTerm(6);
//            contract2.setAmount(new BigDecimal("50000"));
//
//            Contract contract3 = new Contract();
//            contract3.setKeyInterest(10);
//            contract3.setTerm(24);
//            contract3.setAmount(new BigDecimal("200000"));
//
//            contractRepository.save(contract1);
//            contractRepository.save(contract2);
//            contractRepository.save(contract3);
//
//            System.out.println(" Добавлено контрактов: " + contractRepository.count());
//        }
//
//        // ===== 6. Сотрудники (Employes) =====
//        if (employeRepository.count() == 0) {
//            Employe employe1 = new Employe();
//            employe1.setSurname("Смирнова");
//            employe1.setName("Анна");
//            employe1.setMiddleName("Ивановна");
//
//            Employe employe2 = new Employe();
//            employe2.setSurname("Козлов");
//            employe2.setName("Павел");
//            employe2.setMiddleName("Сергеевич");
//
//            Employe employe3 = new Employe();
//            employe3.setSurname("Новикова");
//            employe3.setName("Елена");
//            employe3.setMiddleName("Петровна");
//
//            employeRepository.save(employe1);
//            employeRepository.save(employe2);
//            employeRepository.save(employe3);
//
//            System.out.println(" Добавлено сотрудников: " + employeRepository.count());
//        }
    }
}