public class LargNumInArray {
    public static int getlargest(int num[]){
        int largest=Integer.MIN_VALUE;
        for(int i=0;i<num.length;i++){
            if(largest<num[i]){
                largest=num[i];
            }
        }
        return largest;
    }
    public static void main(String[] args) {
        int num[]={4,7,5,12,4,5,7,9};
        System.out.print("Largest value is : "+getlargest(num));
    }
}
