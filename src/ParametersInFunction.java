import java.util.Scanner;
public class ParametersInFunction {
    public static int CalculateSum(int a,int b ){//parameters or formal parameters.

        int sum= a+b;
        return sum;
    }
    public static void main (String []args){
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter first digit :");
        int a = sc.nextInt();
        System.out.print("Enter second digit :");
        int b = sc.nextInt();
        int sum = CalculateSum(a,b);//arguments or actual parameters.
        System.out.println("Sum = " +sum);
    }
}
