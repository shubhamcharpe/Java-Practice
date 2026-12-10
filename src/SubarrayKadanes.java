public class SubarrayKadanes {
    public static void kedanes(int[] arr){
        int ms=Integer.MIN_VALUE;
        int cs =0;
        for (int i =0;i<arr.length;i++){
            cs=cs+arr[i];
            if(cs<0){
            cs=0;
        }
        ms=Math.max(ms,cs);
    }
        System.out.print(ms);
    }

    public static void main(String[] args) {
        int []num= {-2,-3,4,-1,-2,1,5,-3};
        kedanes(num);
    }
}
