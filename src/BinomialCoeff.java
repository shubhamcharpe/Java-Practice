import java.util.Scanner;
public class BinomialCoeff {
    public static int factorial(int n){
        int f = 1;
        for(int i=1;i<=n;i++) {
            f = f * i;
        }
        return f;
    }
    public static int binocoef(int n ,int r){
        int n_fact = factorial(n);
        int r_fact = factorial(r);
        int nMr_fact= factorial(n-r);
        int binocoef = n_fact/(r_fact*nMr_fact);
        return binocoef;
    }
    public static void main (String[]args){
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter first digit : ");
        int n = sc.nextInt();
        System.out.print("Enter second digit : ");
        int r = sc.nextInt();

        System.out.println(binocoef(10,2));
    }
}

