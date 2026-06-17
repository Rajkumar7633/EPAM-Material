import java.util.*;
public class UniquePairSum {

    public static int countUniquePairSum(int[] nums, int target){
        Set<Integer> seen = new HashSet<>();
        Set<String> pairs = new HashSet<>();

        for(int num : nums){
            int complement = target - num;
            if(seen.contains(complement)){
                int low = Math.min(num, complement);
                int high = Math.max(num, complement);
                pairs.add(low + "," + high);
            }
            seen.add(num);
        }
        return pairs.size();
    }

    public static void main(String[] args) {
        int nums[] = {1,5,7,-1,5};
        System.out.println(countUniquePairSum(nums, 6)); // Output: 2 (pairs are (1,5) and (7,-1))
    }
}
