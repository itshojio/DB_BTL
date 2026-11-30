package com.clothingstore;
import java.sql.*;import java.util.*;import java.io.*;
public final class Db {
 private static final Properties cfg=new Properties();
 static {try(InputStream in=Db.class.getResourceAsStream("/db.properties")){if(in!=null)cfg.load(in);}catch(IOException e){throw new ExceptionInInitializerError(e);}}
 public static Connection open() throws SQLException {
  String url=System.getenv().getOrDefault("DB_URL",cfg.getProperty("db.url","jdbc:mysql://localhost:3306/clothing_store"));
  String user=System.getenv().getOrDefault("DB_USER",cfg.getProperty("db.user","root"));
  String password=System.getenv().getOrDefault("DB_PASSWORD",cfg.getProperty("db.password",""));
  return DriverManager.getConnection(url,user,password);
 }
 public static List<Object[]> query(String sql,Object...args) throws SQLException {
  try(Connection c=open();PreparedStatement ps=c.prepareStatement(sql)){bind(ps,args);try(ResultSet rs=ps.executeQuery()){
   List<Object[]> all=new ArrayList<>();int n=rs.getMetaData().getColumnCount();while(rs.next()){Object[] row=new Object[n];for(int i=0;i<n;i++)row[i]=rs.getObject(i+1);all.add(row);}return all;}}
 }
 public static void update(String sql,Object...args) throws SQLException {try(Connection c=open();PreparedStatement ps=c.prepareStatement(sql)){bind(ps,args);ps.executeUpdate();}}
 public static void bind(PreparedStatement ps,Object...args)throws SQLException{for(int i=0;i<args.length;i++)ps.setObject(i+1,args[i]);}
}
