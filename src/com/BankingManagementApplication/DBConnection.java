package com.BankingManagementApplication;

import java.sql.Connection;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    //    in this section, I am providing the database configuration.
    private static final String url = "jdbc:mysql://127.0.0.1:3306/BANKING_SYSTEM";
    private static final String name = "root";
    private static final String password = "SaifAli890";

    public static Connection getConnection() {
        //        2. In this section, I am providing a Driver class name.
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");

            Connection connection = DriverManager.getConnection(url,name,password);
            return connection;

        } catch (Exception exception) {
            exception.printStackTrace();
        }
        return null;
    }
}
