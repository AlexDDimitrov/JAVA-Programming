package JavaDatabaseConnectivity.JPA;

//https://docs.oracle.com/javaee/6/tutorial/doc/bnbrg.html
//https://jakarta.ee/specifications/persistence/3.0/jakarta-persistence-spec-3.0.html#a4665
//https://en.wikibooks.org/wiki/Java_Persistence/JPQL

import JavaDatabaseConnectivity.JPA.music.Artist;
import jakarta.persistence.*;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Root;

import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class MainQuery {

    public static void main(String[] args) {

        List<Artist> artists = null;
        try (EntityManagerFactory emf = Persistence.createEntityManagerFactory(
                "JavaDatabaseConnectivity.JPA.music");
             EntityManager em = emf.createEntityManager();) {

            var transaction = em.getTransaction();
            transaction.begin();
            artists = getArtistsJPQL(em, "%Stev%");
            artists.forEach(System.out::println);

            var names = getArtistNames(em, "%Greatest Hits%");
            //names.forEach(System.out::println);

            System.out.println("-----------");
            Stream<Artist> sartists = getArtistSQL(em, "Bl%");
            sartists
                    .limit(10)
                            .collect(Collectors.toMap(Artist::getArtistName,
                                    (a) -> a.getAlbums().size(),
                                    Integer::sum,
                                    TreeMap::new))
                    .forEach((k, v) -> System.out.println(k + ": " + v));

//            names
//                    .map(a -> new Artist(
//                            a.get("id", Integer.class),
//                            (String) a.get("name")))
//                    .forEach(System.out::println);

            transaction.commit();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static List<Artist> getArtistsJPQL(EntityManager em, String matchedValue) {

        String jpql = "SELECT a FROM Artist a JOIN albums album " +
                "WHERE album.albumName LIKE ?1 OR album.albumName LIKE ?2";
        var query = em.createQuery(jpql, Artist.class);
        query.setParameter(1, matchedValue);
        query.setParameter(2, "%Best of %");
        return query.getResultList();
    }

    private static Stream<Tuple> getArtistNames(EntityManager em, String matchedValue) {

        String jpql = "SELECT a.artistId id, a.artistName name FROM Artist a " +
                "WHERE a.artistName LIKE ?1";
        var query = em.createQuery(jpql, Tuple.class);
        query.setParameter(1, matchedValue);
        return query.getResultStream();
    }

    private static Stream<Artist> getArtistBuilder(EntityManager em, String matchedValue) {
        CriteriaBuilder builder = em.getCriteriaBuilder();
        CriteriaQuery<Artist> criteriaQuery = builder.createQuery(Artist.class);
        Root<Artist> root = criteriaQuery.from(Artist.class);
        criteriaQuery
                .select(root)
                .where(builder.like(root.get("artistName"), matchedValue))
                .orderBy(builder.asc(root.get("artistName")));
        return em.createQuery(criteriaQuery).getResultStream();

    }

    private static Stream<Artist> getArtistSQL(EntityManager em, String matchedValue) {
        var query = em.createNativeQuery(
                "SELECT * FROM music.artists WHERE artist_name like ?1",
                Artist.class
        );

        query.setParameter(1, matchedValue);
        return query.getResultStream();
    }
}
