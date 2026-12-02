import java.util.Scanner;
public class Factorial {
    public static int factorial(int n){
        int f = 1;
        for(int i=1;i<=n;i++) {
            f = f * i;
        }
        return f;
    }
    public static void main(String[]args){
        Scanner sb = new Scanner(System.in);
        System.out.print("Enter your Number : ");
        int n = sb.nextInt();
        System.out.print(factorial(n));
    }
}
