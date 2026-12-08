import java.util.Scanner;

public class BinarySearch {
    public static int binarysearch(int[] arr,int key){
        int start=0,end =arr.length-1;
        while(start<=end){
            int mid=(start+end)/2;
            //comparison
            if(arr[mid]==key){
                return mid;
            }
            if(arr[mid]<key){//Right
                start=mid+1;
            }else{
                end=mid-1;
            }
        }
        return -1;
    }
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        int arr[]={2,4,6,8,10,12,14,16,22,28};
        System.out.print("Enter the number of elements in the array : ");
        int key =input.nextInt();
        int index = binarysearch(arr,key);
        if(index==-1){
            System.out.println("Not found");
        }
        else{
            System.out.println("Found at index : "+index);
        }
    }
}
