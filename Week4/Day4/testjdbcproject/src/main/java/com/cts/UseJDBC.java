package com.cts;

import java.util.Scanner;

public class UseJDBC {

    public static void main(String[] args) {
        JavaUtil ju = new JavaUtil();
        Scanner sc = new Scanner(System.in);
        
        mainLoop: while (true) {
            System.out.print("Select an option:\n\n1. See All Users\n2. Get a user\n3. Add a user\n4. Update a user\n5. Delete a user\n6. Exit\n\nYour choice: ");
            int choice = sc.nextInt();
            sc.nextLine();

            switch (choice) {
                case 1: {
                    var users = ju.getAllUsers();
                    for (var user : users) {
                        System.out.println(user);
                    }
                    break;
                }
                case 2: {
                    System.out.print("Enter the user id: ");
                    long id = sc.nextLong();
                    sc.nextLine();
                    var user = ju.getUserById(id);
                    System.out.println(user);
                    break;
                }
                case 3: {
                    System.out.print("Enter the user id: ");
                    long id = sc.nextLong();
                    sc.nextLine();
                    System.out.print("Enter the user's first name: ");
                    String firstName = sc.nextLine();
                    System.out.print("Enter the user's last name: ");
                    String lastName = sc.nextLine();
                    System.out.print("Enter the user's email: ");
                    String email = sc.nextLine();

                    var user = new UserDTO(id, firstName, lastName, email);
                    ju.insertUser(user);
                    System.out.println("User created successfully.");
                    break;
                }
                case 4: {
                    System.out.print("Enter the user id: ");
                    long id = sc.nextLong();
                    sc.nextLine();
                    System.out.print("Enter the user's new first name: ");
                    String firstName = sc.nextLine();
                    System.out.print("Enter the user's new last name: ");
                    String lastName = sc.nextLine();
                    System.out.print("Enter the user's new email: ");
                    String email = sc.nextLine();

                    var user = new UserDTO(id, firstName, lastName, email);
                    ju.updateRecord(user);
                    System.out.println("User updated successfully.");
                    break;
                }
                case 5: {
                    System.out.print("Enter the user id: ");
                    long id = sc.nextLong();
                    sc.nextLine();
                    ju.deleteRecord(new UserDTO(id, null, null, null));
                    System.out.println("User deleted successfully.");
                    break;
                }
                case 6: break mainLoop;
                case 7:
                    System.out.println(ju.addNumber(5, 10));
                    break;
                case 8:
                    ju.printMetaData();
                    break;
                default:
                    System.out.println("Invalid option " + choice + ". Please enter a number between 1 and 6.");
                    break;
            }

        }
    }

}