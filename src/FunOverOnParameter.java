import java.util.Scanner;
public class FunOverOnParameter {
    public static int sum(int a,int b){
        return a+b;
    }
    public static int sum(int a,int b, int c){
        return a+b+c;
    }
    public static void main (String[]args){
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter first digit : ");
        int a = sc.nextInt();
        System.out.print("Enter second digit : ");
        int b = sc.nextInt();
        System.out.print("Enter third digit : ");
        int c = sc.nextInt();
        System.out.println(sum(a,b));
        System.out.println(sum(a,b,c));
    }
}
