import java.util.Scanner;
public class Product {
    public static int Multiply(int a,int b){
        int product = a*b;
        return product;
    }
    public static void main(String[]args){
        Scanner sc = new Scanner (System.in);
        System.out.print("Enter first digit : ");
        int a =sc.nextInt();
        System.out.print("Enter Second digit : ");
        int b =sc.nextInt();
        int prod = Multiply(a,b);
       System.out.println("Product of a & b : "+prod);
    }
}
