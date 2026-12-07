import java.util.Scanner;

public class BasicArray {
    public static void main(String[] args) {
        int marks[]= new int[100];
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter Physics number : ");
        marks[0] = sc.nextInt();
        System.out.print("Enter Chemistry number : ");
        marks[1] = sc.nextInt();
        System.out.print("Enter Math number : ");
        marks[2] = sc.nextInt();
        System.out.println("Phy = "+marks[0]);
        System.out.println("Chem = "+marks[1]);
        System.out.println("Math = "+marks[2]);
        //update marks
//        marks[0]=96;
//        System.out.println("Phy = "+marks[2]);

        //OR
        marks[0]=marks[0]+3;
     System.out.println("Updated Phy marks = "+marks[0]);
     int percentage = (marks[0]+marks[2]+marks[3])/3;
     System.out.println("Total Percentage = "+percentage+"%");
     //lenght of array
        System.out.println("length of array : "+marks.length);


    }
}
