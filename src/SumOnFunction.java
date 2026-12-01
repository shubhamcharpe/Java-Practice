import java.util.Scanner;
public class SumOnFunction {
    public static void CalculateSum(){
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter first digit :");
        int a = sc.nextInt();
        System.out.print("Enter second digit :");
        int b = sc.nextInt();
        int sum = a+b;
        System.out.println("Sum = " +sum);
    }
    public static void main (String args[]){
        CalculateSum();
    }
}
