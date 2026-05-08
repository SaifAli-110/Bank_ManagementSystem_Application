package com.BankingManagementApplication;

import java.awt.*;
import java.sql.*;
import java.util.IllegalFormatCodePointException;
import java.util.Scanner;

public class BankingApplication {
    static Scanner
            scanner = new Scanner(System.in);

//    1. Create An Account.
    public static void createAccount(){
        try{
            Connection connection = DBConnection.getConnection();

            System.out.println("Enter account holder name : ");
            String name = scanner.next();

            System.out.println("Enter account number : ");
            String account_number = scanner.next();

            System.out.println("Enter the balance you want to keep in your account");
            double balance = scanner.nextDouble();

            String insertQuery = "INSERT INTO ACCOUNTS(HOLDER_NAME,ACCOUNT_NUMBER,BALANCE) VALUES (?,?,?)";
            PreparedStatement preparedStatement = connection.prepareStatement(insertQuery);
            preparedStatement.setString(1,name);
            preparedStatement.setString(2,account_number);
            preparedStatement.setDouble(3,balance);

            int RowAffected = preparedStatement.executeUpdate();
            if (RowAffected > 0){
                System.out.println("Create an account successfully.!");
            }else{
                System.out.println("Account doesn't create there are some problem.");
            }

        }catch (Exception exception){
            exception.printStackTrace();
        }
    }

//    2. Deposit Amount.
    public static void depositMoney(){

        try{
            Connection connection = DBConnection.getConnection();

            System.out.println("Enter account number: ");
            String account_number = scanner.next();

            System.out.println("Enter amount you want to deposit: ");
            double amount = scanner.nextDouble();

            String depositQuery = "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? WHERE ACCOUNT_NUMBER = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(depositQuery);

            preparedStatement.setDouble(1,amount);
            preparedStatement.setString(2,account_number);

            int rowAffected = preparedStatement.executeUpdate();
            if (rowAffected > 0){

                String depositQuery1
                        = "INSERT INTO TRANSACTIONS(FROM_ACCOUNT,TO_ACCOUNT,ACC_TYPE,AMOUNT) values (?,?,?,?)";

                PreparedStatement depositPs = connection.prepareStatement(depositQuery1);

                depositPs.setString(1,account_number);
                depositPs.setString(2,account_number);
                depositPs.setString(3,"DEPOSIT");
                depositPs.setDouble(4,amount);

                depositPs.executeUpdate();
                System.out.println("Money deposit successfully..!");
            }else{
                System.out.println("Money doesn't deposit..!");
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }

//    withdraw money.
    public static void withdrawMoney(){
        try {
            Connection connection = DBConnection.getConnection();

            System.out.println("Enter the account number: ");
            String account_number = scanner.next();

            System.out.println("Enter amount you want to withdraw: ");
            double amount = scanner.nextDouble();

            String withdrawQuery
                    = "SELECT BALANCE FROM ACCOUNTS WHERE ACCOUNT_NUMBER = ?";
            PreparedStatement preparedStatement = connection.prepareStatement(withdrawQuery);
            preparedStatement.setString(1,account_number);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){
                Double balance = resultSet.getDouble("BALANCE");

                if (balance >= amount){
                    String updateBalanceQuery
                            = "UPDATE ACCOUNTS SET BALANCE = BALANCE - ? WHERE ACCOUNT_NUMBER = ?";

                    PreparedStatement withdrawPs = connection.prepareStatement(updateBalanceQuery);

                    withdrawPs.setDouble(1,amount);
                    withdrawPs.setString(2,account_number);
                    withdrawPs.executeUpdate();

                    String transactionQuery
                            = "INSERT INTO TRANSACTIONS(FROM_ACCOUNT,TO_ACCOUNT,ACC_TYPE,amount) values (?,?,?,?)";

                    PreparedStatement preparedStatement1 = connection.prepareStatement(transactionQuery);
                    preparedStatement1.setString(1,account_number);
                    preparedStatement1.setString(2,account_number);
                    preparedStatement1.setString(3,"WITHDRAW");
                    preparedStatement1.setDouble(4,amount);

                    preparedStatement1.executeUpdate();
                    System.out.println("Money Withdraw successfully..!");
                }else{
                    System.out.println("InSufficient Balance");
                }
            }

        }catch (Exception exception){
            exception.printStackTrace();
        }
    }

//    Transfer Money, transaction handling commit and rollback.
    public static void transferMoney(){
        Connection connection = null;

        try {
            connection = DBConnection.getConnection();

//            No transaction Automaticall.
            connection.setAutoCommit(false);

            System.out.println("Enter the account number to transfer from account: ");
            String fromAcc = scanner.next();

            System.out.println("Enter the account number to credit in account : ");
            String toAcc = scanner.next();

            System.out.println("Enter the amount you want to transfer : ");
            double amount = scanner.nextDouble();

//            Check the balance from an account before the transfer the money.

            String checkQuery
                    = "SELECT BALANCE FROM ACCOUNTS WHERE ACCOUNT_NUMBER = ?";

            PreparedStatement preparedStatement = connection.prepareStatement(checkQuery);
            preparedStatement.setString(1,fromAcc);

            ResultSet resultSet = preparedStatement.executeQuery();
            if (resultSet.next()){

                double balance = resultSet.getDouble("BALANCE");

                if (balance >= amount){
//                    debit query
                    String debitBalanceQuery = "UPDATE ACCOUNTS SET BALANCE = BALANCE - ? WHERE ACCOUNT_NUMBER = ?";
                    PreparedStatement debitPs = connection.prepareStatement(debitBalanceQuery);
                    debitPs.setDouble(1,amount);
                    debitPs.setString(2,fromAcc);
                    debitPs.executeUpdate();

//                    credit query.
                    String creditBalanceQuery = "UPDATE ACCOUNTS SET BALANCE = BALANCE + ? WHERE ACCOUNT_NUMBER = ?";
                    PreparedStatement creditPs = connection.prepareStatement(creditBalanceQuery);
                    creditPs.setDouble(1,amount);
                    creditPs.setString(2,toAcc);
                    creditPs.executeUpdate();

//                    Transaction Record.
                    String transactionQuery
                            = "INSERT INTO TRANSACTIONS(FROM_ACCOUNT,TO_ACCOUNT,ACC_TYPE,amount) values (?,?,?,?)";

                    PreparedStatement transactionPs = connection.prepareStatement(transactionQuery);
                    transactionPs.setString(1,fromAcc);
                    transactionPs.setString(2,toAcc);
                    transactionPs.setString(3,"TRANSFER");
                    transactionPs.setDouble(4,amount);

                    transactionPs.executeUpdate();
                    connection.commit();

                    System.out.println("Money transaction successfully..!");
                }else{
                    connection.rollback();
                    System.out.println("Insufficient Balance please deposit some money after transfer.!");
                }
            }
        }catch (Exception exception){
            try{
                connection.rollback();
            }catch (Exception e){
                e.printStackTrace();
            }
            exception.printStackTrace();
        }
    }

//    Track Transaction History.
    public static void transactionHistory(){
        try {
            Connection connection = DBConnection.getConnection();

            Statement statement = connection.createStatement();

            String TrackHistoryQuery = "SELECT * FROM TRANSACTIONS";
            ResultSet resultSet = statement.executeQuery(TrackHistoryQuery);
            while (resultSet.next()){
                System.out.println("-----------------------------------------------------------------------");
                System.out.println("Account Id: "+resultSet.getInt("ID"));
                System.out.println("Account Type: "+resultSet.getString("ACC_TYPE"));
                System.out.println("Amount: "+resultSet.getDouble("AMOUNT"));
                System.out.println("Transaction Date : "+resultSet.getTimestamp("TRANSACTION_DATE"));
            }
        }catch (Exception e){
            e.printStackTrace();
        }
    }
    public static void main(String[] args){

        Toolkit.getDefaultToolkit().beep();
//        1. In this section, I am providing a Connection to the database
        while (true){
            System.out.println("==================================================================================");
            System.out.println("-----------------| Banking Management System Application |-------------------");
            System.out.println("==================================================================================");
            System.out.println("\nSelect An Option you want to perform: ");

            System.out.println("1. Create an account: ");
            System.out.println("2. Deposit Money: ");
            System.out.println("3. Withdraw Money: ");
            System.out.println("4. Transfer Money: ");
            System.out.println("5. Transaction History: ");
            System.out.println("6. Exit: ");
            System.out.println("------------------------------------------------------------------------------------");

            Scanner
                    scanner = new Scanner(System.in);
            System.out.println("Enter your choice: ");
            int choice = scanner.nextInt();

            switch (choice){
                case 1:
                    createAccount();
                    break;

                case 2:
                    depositMoney();
                    break;

                case 3:
                    withdrawMoney();
                    break;

                case 4:
                    transferMoney();
                    break;

                case 5:
                    transactionHistory();
                    break;

                case 6:
                    System.out.println("Thank you for using this application for Bank Transaction..!");
                    System.exit(0);
                    break;

                default:
                    System.out.println("Invalid Choice Please Try Again..!");
            }
        }

    }
}
