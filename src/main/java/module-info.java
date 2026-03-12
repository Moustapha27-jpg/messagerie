module isi.sn.messagerie {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires static lombok;
    requires org.hibernate.orm.core;
    requires jbcrypt;


    opens isi.sn.messagerie to javafx.fxml;
    opens isi.sn.messagerie.entity to org.hibernate.orm.core;
    opens isi.sn.messagerie.controller to javafx.fxml;

    exports isi.sn.messagerie;
}