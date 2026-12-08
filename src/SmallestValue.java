
public class SmallestValue {
    public static int getSmallest(int num[]){
        int Smallest=Integer.MAX_VALUE;
        for(int i=0;i<num.length;i++){
            if(Smallest>num[i]){
                Smallest=num[i];
            }
        }
        return Smallest;
    }
    public static void main(String[] args) {
        int num[]={4,7,5,12,4,5,7,9};
        System.out.print("Largest value is : "+getSmallest(num));
    }
}
