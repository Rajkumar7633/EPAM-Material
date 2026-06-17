import java.util.HashSet;
import java.util.Set;

public class LongestUniqueSubarray {

    public static  int longestUniqueSubarray(int []nums){
        Set<Integer> set = new HashSet<>();
        int left =0;
        int maxLen = 0;

        for(int right = 0; right < nums.length; right++){
            while(set.contains(nums[right])){
                set.remove(nums[left]);
                left++;
            }
            set.add(nums[right]);
            maxLen = Math.max(maxLen, right - left +1);
        }
        return maxLen;
    }

    public static void main(String[] args) {
        int [] nums = {4,2,4,5,6};
        System.out.println(longestUniqueSubarray(nums));
    }
}
