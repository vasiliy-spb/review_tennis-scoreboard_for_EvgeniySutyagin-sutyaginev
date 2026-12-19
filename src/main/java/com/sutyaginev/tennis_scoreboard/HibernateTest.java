package com.sutyaginev.tennis_scoreboard;

import com.sutyaginev.tennis_scoreboard.config.SpringConfig;
import com.sutyaginev.tennis_scoreboard.dao.PlayerDAO;
import com.sutyaginev.tennis_scoreboard.model.Player;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.dao.DataIntegrityViolationException;

// Неиспользуемый в приложении код стоит удалять перед коммитом.
public class HibernateTest {
    public static void main(String[] args) {
//        Configuration configuration = new Configuration().addAnnotatedClass(Player.class);
//
//        Session session;
//        try (SessionFactory sessionFactory = configuration.buildSessionFactory()) {
//            session = sessionFactory.openSession();
//
//            session.beginTransaction();
//
//            Player player = session.find(Player.class, 1);
//            System.out.println(player.getName());
//
//            Player player = new Player("Vera");
//            session.persist(player);
//
//            Player player = session.find(Player.class, 2);
//            player.setName("VeraTheBest");
//
//            Player player = session.find(Player.class, 2);
//            session.remove(player);
//
//            session.getTransaction().commit();

//        try (AnnotationConfigApplicationContext context =
//                     new AnnotationConfigApplicationContext(SpringConfig.class)) {
//
//            PlayerDAO playerDAO = context.getBean(PlayerDAO.class);
//
//            Player player = new Player("Alena");
//            playerDAO.savePlayer(player);
//
//            System.out.println(playerDAO.getPlayer(player.getId()));
//        }

//        try (AnnotationConfigApplicationContext context =
//                     new AnnotationConfigApplicationContext(SpringConfig.class)) {
//
//            MatchDAO matchDAO = context.getBean(MatchDAO.class);
//            PlayerDAO playerDAO = context.getBean(PlayerDAO.class);
//            CurrentMatchService currentMatchService = context.getBean(CurrentMatchService.class);
//
//            matchDAO.getMatch(234L);
//            playerDAO.getPlayer(234L);
//
//            UUID uuid = currentMatchService.createCurrentMatch("Ilya", "Evgen");
//
//            for (int i = 0; i < 48; i++) {
//                currentMatchService.addPointToPlayer(uuid, "Ilya");
//            }
//
//            System.out.println(currentMatchService.getCurrentMatch(uuid));
//        }

        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(SpringConfig.class)) {
            PlayerDAO playerDAO = context.getBean(PlayerDAO.class);
            playerDAO.savePlayer(new Player("Yakov"));
        } catch (DataIntegrityViolationException ex) {
            System.out.println("DataIntegrityViolationException");
        }
    }
}
