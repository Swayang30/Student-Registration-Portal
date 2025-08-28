import java.io.*;
import java.sql.Date;
import java.util.Scanner;

class Candidate {
    String name;
    int roll_number;
    String password;
    int obtained_marks = 0;
    int correct = 0;
    int incorrect = 0;
    static int test_id = 1001;
    int tst_id = test_id;

    void create_user(Scanner sc) {
        System.out.println("Welcome to Student Registration Portal\n");
        System.out.print("Enter the name of the user: ");
        name = sc.nextLine();
        System.out.print("Enter the Roll number of the user: ");
        roll_number = Integer.parseInt(sc.nextLine());
        System.out.print("Enter the Password of the user: ");
        password = sc.nextLine();
        System.out.println("\nUser created successfully with Roll number: " + roll_number);
        System.out.println("Your test ID is: " + tst_id);
        System.out.println("Please remember your test ID for future reference.");
        test_id++;
        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            System.out.println("Caught: " + e.getMessage());
        }
    }

    void update_profile(Scanner in) {
        System.out.println("Welcome to Student Profile Update Portal");
        System.out.println("Update Options:\n1. Name\n2. Roll Number\n3. Password");
        int ch = Integer.parseInt(in.nextLine());
        switch (ch) {
            case 1:
                System.out.print("Enter the new name: ");
                name = in.nextLine();
                break;
            case 2:
                System.out.print("Enter the new Roll Number: ");
                roll_number = Integer.parseInt(in.nextLine());
                break;
            case 3:
                System.out.print("Enter the new Password: ");
                password = in.nextLine();
                break;
            default:
                System.out.println("Invalid choice");
        }
    }
}

class Portal {

    void login(Candidate[] users, int totalUsers, Scanner in) {
        System.out.println("Welcome to Student Login Portal");
        System.out.print("Enter Test ID: ");
        int testId = Integer.parseInt(in.nextLine());
        System.out.print("Enter Roll Number: ");
        int roll = Integer.parseInt(in.nextLine());
        System.out.print("Enter Password: ");
        String pass = in.nextLine();

        for (Candidate user : users) {
            if (user.tst_id == testId && user.roll_number == roll && user.password.equals(pass)) {
                System.out.println("Login Successful. Press Enter to begin the test.");
                in.nextLine(); // wait for Enter
                run_test(user, in);
                return;
            }
        }
        System.out.println("Login Failed. Please check your credentials.");
    }

    void run_test(Candidate user, Scanner sc) {
        String fileName = "question.text";
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            Date startTime = new Date(System.currentTimeMillis());
            Date endTime = new Date(startTime.getTime() + 60 * 1000);

            System.out.println("Test started at " + startTime + "\nThe test will end at " + endTime);

            String line;
            while ((line = br.readLine()) != null) {
                if (new Date(System.currentTimeMillis()).before(endTime)) {
                    System.out.println(line);
                    System.out.print("Ans: ");
                    String input = sc.nextLine();
                    String ansFileName = "answer_user_" + user.tst_id + ".txt";
                    try (BufferedWriter bw = new BufferedWriter(new FileWriter(ansFileName, true))) {
                        bw.write(input);
                        bw.newLine();
                    }
                } else {
                    System.out.println("Time's up! The test has ended.");
                    break;
                }
            }

            System.out.println("Test Completed for:\nName: " + user.name + "\nRoll: " + user.roll_number + "\nTest ID: " + user.tst_id);
            System.out.println("Press Enter to continue.");
            sc.nextLine();
        } catch (IOException e) {
            System.err.format("IO Exception: %s%n", e);
        }

        evaluate_marks(user, sc);
    }

    void evaluate_marks(Candidate user, Scanner sc) {
        String userAns = "answer_user_" + user.tst_id + ".txt";
        String answerKey = "answer_key.txt";

        try (BufferedReader brUser = new BufferedReader(new FileReader(userAns));
             BufferedReader brKey = new BufferedReader(new FileReader(answerKey))) {

            String userAnswer, correctAnswer;
            while ((userAnswer = brUser.readLine()) != null &&
                   (correctAnswer = brKey.readLine()) != null) {
                if (userAnswer.equalsIgnoreCase(correctAnswer)) {
                    user.obtained_marks++;
                    user.correct++;
                } else {
                    user.incorrect++;
                }
            }

            System.out.println("\nResults:");
            System.out.println("Marks Obtained: " + user.obtained_marks);
            System.out.println("Correct Answers: " + user.correct);
            System.out.println("Incorrect Answers: " + user.incorrect);
            System.out.println("Press Enter to continue.");
            sc.nextLine();

        } catch (IOException e) {
            System.err.format("Error reading files: %s%n", e);
        }
    }
}

public class Task4 {
    public static void main(String[] args) {
        Scanner in = new Scanner(System.in);
        System.out.print("Enter number of students to register: ");
        int n = Integer.parseInt(in.nextLine());
        Candidate[] students = new Candidate[n];

        for (int i = 0; i < n; i++) {
            students[i] = new Candidate();
            students[i].create_user(in);
        }

        System.out.print("Do you want to update a profile? (y/n): ");
        String choice = in.nextLine().trim();
        if (choice.equalsIgnoreCase("y")) {
            System.out.print("Enter the test ID of the candidate: ");
            int tid = Integer.parseInt(in.nextLine());
            boolean found = false;
            for (Candidate student : students) {
                if (student.tst_id == tid) {
                    student.update_profile(in);
                    found = true;
                    break;
                }
            }
            if (!found)
                System.out.println("Candidate not found.");
        }

        Portal portal = new Portal();

        while (true) {
            portal.login(students, n, in);
            System.out.print("Do you want to continue? (y/n): ");
            String cont = in.nextLine().trim();
            if (!cont.equalsIgnoreCase("y")) {
                break;
            }
        }

        System.out.println("\nFinal Results:");
        for (Candidate student : students) {
            System.out.println("Roll: " + student.roll_number + " | Name: " + student.name + " | Marks: " + student.obtained_marks);
        }

        in.close();
    }
}
