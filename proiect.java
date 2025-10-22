package ro.tema.jdbc;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class proiect {
    public static void main(String[] args) {
        try {
            ClientDAO dao = new ClientDAOImpl();
            // CREATE
            dao.create(new Client("Ion","Bucuresti","Str. X",5000));
            // READ
            for (Client c : dao.findAll()) System.out.println(c);
            // UPDATE (capital = 7000 WHERE id = 1)
            Client c1 = dao.findById(1);
            if (c1!=null) { c1.setCapital(7000); dao.update(c1); }
            else dao.update(new Client(1,null,null,null,7000));
            // DELETE (WHERE id = 1)
            dao.delete(1);
        } catch (Exception e) { e.printStackTrace(); }
    }

    // model
    static class Client {
        int id; String name, oras, adresa; int capital;
        Client() {}
        Client(String name,String oras,String adresa,int capital){this.name=name;this.oras=oras;this.adresa=adresa;this.capital=capital;}
        Client(int id,String name,String oras,String adresa,int capital){this.id=id;this.name=name;this.oras=oras;this.adresa=adresa;this.capital=capital;}
        public void setId(int id){this.id=id;} public int getId(){return id;}
        public void setCapital(int capital){this.capital=capital;} public int getCapital(){return capital;}
        @Override public String toString(){return id+" | "+name+" | "+oras+" | "+adresa+" | "+capital;}
    }

    interface ClientDAO {
        Client create(Client c) throws SQLException;
        Client findById(int id) throws SQLException;
        List<Client> findAll() throws SQLException;
        void update(Client c) throws SQLException;
        void delete(int id) throws SQLException;
    }

    static class ClientDAOImpl implements ClientDAO{
        final String URL="jdbc:mysql://localhost:3306/tema1", USER="root", PASS="";
        public Client create(Client c) throws SQLException {
            try(Connection conn=DriverManager.getConnection(URL,USER,PASS);
                PreparedStatement ps=conn.prepareStatement("INSERT INTO client(name,oras,adresa,capital) VALUES(?,?,?,?)", Statement.RETURN_GENERATED_KEYS)){
                ps.setString(1,c.name); ps.setString(2,c.oras); ps.setString(3,c.adresa); ps.setInt(4,c.capital); ps.executeUpdate();
                try(ResultSet k=ps.getGeneratedKeys()){ if(k.next()) c.setId(k.getInt(1)); }
                return c;
            }
        }
        public Client findById(int id) throws SQLException {
            try(Connection conn=DriverManager.getConnection(URL,USER,PASS);
                PreparedStatement ps=conn.prepareStatement("SELECT * FROM client WHERE id=?")){
                ps.setInt(1,id);
                try(ResultSet rs=ps.executeQuery()){ if(rs.next()) return new Client(rs.getInt("id"),rs.getString("name"),rs.getString("oras"),rs.getString("adresa"),rs.getInt("capital")); }
            }
            return null;
        }
        public List<Client> findAll() throws SQLException {
            List<Client> l=new ArrayList<>();
            try(Connection conn=DriverManager.getConnection(URL,USER,PASS);
                PreparedStatement ps=conn.prepareStatement("SELECT * FROM client");
                ResultSet rs=ps.executeQuery()){
                while(rs.next()) l.add(new Client(rs.getInt("id"),rs.getString("name"),rs.getString("oras"),rs.getString("adresa"),rs.getInt("capital")));
            }
            return l;
        }
        public void update(Client c) throws SQLException {
            try(Connection conn=DriverManager.getConnection(URL,USER,PASS);
                PreparedStatement ps=conn.prepareStatement("UPDATE client SET capital=? WHERE id=?")){
                ps.setInt(1,c.getCapital()); ps.setInt(2,c.getId()); ps.executeUpdate();
            }
        }
        public void delete(int id) throws SQLException {
            try(Connection conn=DriverManager.getConnection(URL,USER,PASS);
                PreparedStatement ps=conn.prepareStatement("DELETE FROM client WHERE id=?")){
                ps.setInt(1,id); ps.executeUpdate();
            }
        }
    }
}
