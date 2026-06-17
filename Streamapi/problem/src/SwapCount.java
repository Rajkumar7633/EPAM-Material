public class SwapCount {

    public  static int minSwap(int arr[]){
        int zeroCount =0;
        for(int num : arr){
            if(num ==0){
                zeroCount++;
            }

        }
        int swap =0;
        for(int i=0;i<zeroCount;i++){
            if(arr[i] ==1){
                swap++;
            }
        }
        return  swap;
    }

    public static void main(String[] args) {
        int arr[] = {1, 0,1,0,1,0};
        System.out.println(minSwap(arr));
    }
}
