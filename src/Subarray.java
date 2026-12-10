public class Subarray {
    public static void subarray(int arr[]) {
        int ts = 0;
        for(int i=0;i<arr.length;i++) {
            int start =i;
            for (int j=i;j<arr.length;j++) {
                int end = j;
                for(int k=start;k<=end;k++) {
                    System.out.print(arr[k]+" ");
                }
                ts++;
                System.out.println();
            }
            System.out.println();
        }
        System.out.println("Total subarrays in array is: "+ts);
    }
public static void  main(String[] args) {
    int arr []= {3,9,6,56,4,2,5};
    subarray(arr);
}

}
