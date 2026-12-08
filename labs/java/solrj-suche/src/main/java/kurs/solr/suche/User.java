package kurs.solr.suche;

import java.util.Date;
import java.util.List;
import org.apache.solr.client.solrj.beans.Field;

/**
 * Ein Dokument aus dem Core user als Java-Objekt. SolrJ füllt die Felder über die Annotation
 * {@link Field}; ohne Namensangabe gilt der Name der Variable als Feldname.
 */
public class User {

    @Field public String id;
    @Field public String vorname;
    @Field public String nachname;
    @Field public String email;
    @Field public String abteilung;
    @Field public String standort;
    @Field public List<String> rollen;
    @Field public Date eintritt;
    @Field public Boolean aktiv;
    @Field public List<String> sprachen;

    /** SolrJ braucht einen Konstruktor ohne Parameter. */
    public User() {}
}
