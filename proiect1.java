package ro.tema.jdbc;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class proiect1 {
    public static void main(String[] args) {
        try {
            AngajatDAO dao = new AngajatDAOImpl("jdbc:mysql://localhost:3306/tema1","root","");
            // CREATE
            dao.create(new Angajat("Ion Pop","Cluj","Manager",5000));
            // READ
            for (Angajat a : dao.findAll()) System.out.println(a);
            // UPDATE salariu = 5500 WHERE nume = 'Ion Pop'
            dao.updateSalaryByName("Ion Pop",5500);
            // DELETE WHERE nume = 'Ion Pop'
            dao.deleteByName("Ion Pop");
        } catch(Exception e){ e.printStackTrace(); }
    }

    static class Angajat {
        int id; String nume, oras, functie; int salariu;
        Angajat() {}
        Angajat(String nume,String oras,String functie,int salariu){this.nume=nume;this.oras=oras;this.functie=functie;this.salariu=salariu;}
        Angajat(int id,String nume,String oras,String functie,int salariu){this.id=id;this.nume=nume;this.oras=oras;this.functie=functie;this.salariu=salariu;}
        public void setId(int id){this.id=id;} public int getId(){return id;}
        @Override public String toString(){return id+" "+nume+" "+oras+" "+functie+" "+salariu;}
    }

    interface AngajatDAO {
        Angajat create(Angajat a) throws SQLException;
        List<Angajat> findAll() throws SQLException;
        void updateSalaryByName(String nume,int newSal) throws SQLException;
        void deleteByName(String nume) throws SQLException;
    }

    static class AngajatDAOImpl implements AngajatDAO {
        final String URL, USER, PASS;
        AngajatDAOImpl(String url,String user,String pass){URL=url;USER=user;PASS=pass;}
        public Angajat create(Angajat a) throws SQLException {
            try(Connection c=DriverManager.getConnection(URL,USER,PASS);
                PreparedStatement ps=c.prepareStatement("INSERT INTO angajat(nume,oras,functie,salariu) VALUES(?,?,?,?)", Statement.RETURN_GENERATED_KEYS)){
                ps.setString(1,a.nume); ps.setString(2,a.oras); ps.setString(3,a.functie); ps.setInt(4,a.salariu); ps.executeUpdate();
                try(ResultSet k=ps.getGeneratedKeys()){ if(k.next()) a.setId(k.getInt(1)); }
                return a;
            }
        }
        public List<Angajat> findAll() throws SQLException {
            List<Angajat> l=new ArrayList<>();
            try(Connection c=DriverManager.getConnection(URL,USER,PASS);
                PreparedStatement ps=c.prepareStatement("SELECT * FROM angajat");
                ResultSet rs=ps.executeQuery()){
                while(rs.next()) l.add(new Angajat(rs.getInt("id"),rs.getString("nume"),rs.getString("oras"),rs.getString("functie"),rs.getInt("salariu")));
            }
            return l;
        }
        public void updateSalaryByName(String nume,int newSal) throws SQLException {
            try(Connection c=DriverManager.getConnection(URL,USER,PASS);
                PreparedStatement ps=c.prepareStatement("UPDATE angajat SET salariu=? WHERE nume=?")){
                ps.setInt(1,newSal); ps.setString(2,nume); ps.executeUpdate();
            }
        }
        public void deleteByName(String nume) throws SQLException {
            try(Connection c=DriverManager.getConnection(URL,USER,PASS);
                PreparedStatement ps=c.prepareStatement("DELETE FROM angajat WHERE nume=?")){
                ps.setString(1,nume); ps.executeUpdate();
            }
        }
    }
}
