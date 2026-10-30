import java.util.Scanner;
public class Inputs {
    public static void main(String[]args){
        Scanner sc = new Scanner (System.in);
        System.out.print("Enter your Name :");
        String name = sc.nextLine();
        System.out.print("Enter your Age :");
        int age = sc.nextInt();
        System.out.println("Your name is :"+name);
        System.out.println("Your Age is :"+age);
        sc.close();
    }
}
