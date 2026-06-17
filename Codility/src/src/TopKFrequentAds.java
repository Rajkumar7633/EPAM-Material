import java.util.*;
public class TopKFrequentAds {


    static class Ad{

        String adId;
        int freq;

        Ad(String adId, int freq){
            this.adId = adId;
            this.freq = freq;
        }

    }

    private final int k;

    private final Map<String,Integer> freqMap;

    private  final PriorityQueue<Ad> minHeap;

    public  TopKFrequentAds(int k){
        this.k = k;
        this.freqMap = new HashMap<>();
        minHeap = new PriorityQueue<>(
                Comparator.comparingInt(a -> a.freq)
        );
    }

    public void recordClick(String adId){
        int newFreq = freqMap.getOrDefault(adId,0)+1;

        freqMap.put(adId, newFreq);
        minHeap.removeIf(ad -> ad.adId.equals(adId));
        minHeap.offer(new Ad(adId, newFreq));
        if(minHeap.size()>k){
            minHeap.poll();
        }
    }

    public  List<String> getTopKAds(){
       List<Ad> list = new ArrayList<>(minHeap);

       list.sort((a,b) -> Integer.compare(b.freq, a.freq));

       List<String > result = new ArrayList<>();

       for(Ad ad : list){
           result.add(ad.adId);
       }
       return result;
    }

    public static void main(String[] args) {
        TopKFrequentAds tracker = new TopKFrequentAds(2);
        tracker.recordClick("ad5");
        tracker.recordClick("ad6");
        tracker.recordClick("ad5");
        tracker.recordClick("ad6");
        tracker.recordClick("ad6");

        System.out.println(tracker.getTopKAds());
    }

}
