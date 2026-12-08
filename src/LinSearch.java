import java.util.Scanner;

public class LinSearch {
    public static int LinearSearch(int num[],int key){
        for (int i=0;i<num.length;i++){
            if(num[i]==key){
                return i;
            }
        }
        return -1;
    }
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int num[]= {3,44,2,6,4,0,90,5};
        System.out.print("Enter the number of elements in the array : ");
        int key=input.nextInt();
        int index=LinearSearch(num,key);
        if(index==-1){
            System.out.println("Not found");
        }else{
            System.out.println("key is at index : "+index);
        }
        input.close();
    }
}
