import java.io.*;
import java.util.Scanner;
import java.sql.Date;

class Candidate {
    String name;
    int rollNumber;
    String password;
    int obtainedMarks = 0;
    int correct = 0;
    int incorrect = 0;
    static int testCounter = 1001;
    int testId = testCounter++;

    void createUser(Scanner sc) {
        System.out.println("Welcome to Student Registration Portal\n");
        System.out.print("Enter the name of the user: ");
        sc.nextLine(); // Clear the buffer
        name = sc.nextLine();
        System.out.print("Enter the Roll number of the user: ");
        rollNumber = sc.nextInt();
        System.out.print("Enter the Password of the user: ");
        password = sc.next();
        System.out.println("\nUser created successfully with Roll number: " + rollNumber);
        System.out.println("Your test ID is: " + testId);
        System.out.println("Please remember your test ID for future reference.");

        try {
            Thread.sleep(2000);
        } catch (InterruptedException e) {
            System.out.println("Interrupted");
        }
    }

    void updateProfile(Scanner sc) {
        System.out.println("\nWelcome to Student Profile Update Portal");
        System.out.println("What would you like to update?\n1. Name\n2. Roll Number\n3. Password");
        int choice = sc.nextInt();
        sc.nextLine(); // Clear buffer
        switch (choice) {
            case 1:
                System.out.print("Enter new name: ");
                name = sc.nextLine();
                break;
            case 2:
                System.out.print("Enter new Roll Number: ");
                rollNumber = sc.nextInt();
                break;
            case 3:
                System.out.print("Enter new Password: ");
                password = sc.next();
                break;
            default:
                System.out.println("Invalid choice");
        }
    }
}

public class Task41 {

    public static void runTest(Candidate user, Scanner sc) {
        String fileName = "question.text";
        try (BufferedReader br = new BufferedReader(new FileReader(fileName))) {
            String line;
            long startTime = System.currentTimeMillis();
            long endTime = startTime + 60000;
            System.out.println("Test started. You have 60 seconds.\n");

            while ((line = br.readLine()) != null) {
                if (System.currentTimeMillis() < endTime) {
                    System.out.println(line);
                    System.out.print("Ans: ");
                    sc.nextLine(); // Clear previous newline
                    String input = sc.nextLine();
                    try (BufferedWriter bw = new BufferedWriter(new FileWriter("answer_user_" + user.testId + ".txt", true))) {
                        bw.write(input);
                        bw.newLine();
                    }
                } else {
                    System.out.println("Time's up! The test has ended.");
                    break;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading questions: " + e);
        }

        evaluateMarks(user);
    }

    public static void evaluateMarks(Candidate user) {
        String userFile = "answer_user_" + user.testId + ".txt";
        try (
            BufferedReader userAnswers = new BufferedReader(new FileReader(userFile));
            BufferedReader answerKey = new BufferedReader(new FileReader("answer_key.txt"))
        ) {
            String correctAns, userAns;
            while ((correctAns = answerKey.readLine()) != null && (userAns = userAnswers.readLine()) != null) {
                if (correctAns.equalsIgnoreCase(userAns)) {
                    user.obtainedMarks++;
                    user.correct++;
                } else {
                    user.incorrect++;
                }
            }
        } catch (IOException e) {
            System.err.println("Error reading files: " + e);
        }

        System.out.println("\nMarks Summary for " + user.name);
        System.out.println("Correct Answers: " + user.correct);
        System.out.println("Incorrect Answers: " + user.incorrect);
        System.out.println("Total Marks: " + user.obtainedMarks);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);

        System.out.print("Enter number of students to register: ");
        int n = sc.nextInt();
        Candidate[] students = new Candidate[n];

        for (int i = 0; i < n; i++) {
            students[i] = new Candidate();
            students[i].createUser(sc);
        }

        System.out.print("\nDo you want to update a profile? (y/n): ");
        String update = sc.next();
        if (update.equalsIgnoreCase("y")) {
            System.out.print("Enter the test ID of the candidate to update: ");
            int id = sc.nextInt();
            boolean found = false;
            for (Candidate c : students) {
                if (c.testId == id) {
                    c.updateProfile(sc);
                    found = true;
                    break;
                }
            }
            if (!found) System.out.println("No user found with that test ID.");
        }

        boolean running = true;
        while (running) {
            System.out.print("\nDo you want to start a test? (y/n): ");
            String start = sc.next();
            if (!start.equalsIgnoreCase("y")) break;

            System.out.print("Enter test ID: ");
            int id = sc.nextInt();
            System.out.print("Enter Roll Number: ");
            int roll = sc.nextInt();
            System.out.print("Enter Password: ");
            String pass = sc.next();

            boolean loginSuccess = false;
            for (Candidate c : students) {
                if (c.testId == id && c.rollNumber == roll && c.password.equals(pass)) {
                    System.out.println("Login successful! Starting test...");
                    runTest(c, sc);
                    loginSuccess = true;
                    break;
                }
            }
            if (!loginSuccess) System.out.println("Login failed. Check credentials.");

            System.out.print("Do you want to continue? (y/n): ");
            String cont = sc.next();
            if (!cont.equalsIgnoreCase("y")) running = false;
        }

        System.out.println("\nFinal Report of All Students:");
        for (Candidate c : students) {
            System.out.println("Name: " + c.name + ", Roll: " + c.rollNumber + ", Marks: " + c.obtainedMarks);
        }

        sc.close();
    }
}