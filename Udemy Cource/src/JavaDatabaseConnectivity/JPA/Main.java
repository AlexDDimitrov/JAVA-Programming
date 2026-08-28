package JavaDatabaseConnectivity.JPA;

// Right click Udemy Cource -> Module Settings -> Libraries -> + -> From Maven -> type: org.hibernate.orm:hibernate-core:7.5.0.Final

import JavaDatabaseConnectivity.JPA.music.Artist;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Persistence;

public class Main {

    public static void main(String[] args) {
        try (var sessionFactory =
                     Persistence.createEntityManagerFactory(
                             "JavaDatabaseConnectivity.JPA.music");
             EntityManager entityManager = sessionFactory.createEntityManager();
        ) {
            var transaction = entityManager.getTransaction();
            transaction.begin();
            //entityManager.persist(new Artist("Muddy Water"));
            //              ^ add to table

            Artist artist = entityManager.find(Artist.class, 203);
            //                            ^ read from table
            //artist.removeDuplicates();
            System.out.println(artist);
            artist.addAlbum("The Best of Muddy Waters");
            System.out.println(artist);

            //entityManager.remove(artist);
            //              ^ delete from table

            //artist.setArtistName("Muddy Waters");
            //       ^ update

//            Artist artist = new Artist(203, "Muddy Waters");
//            entityManager.merge(artist);


            transaction.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

