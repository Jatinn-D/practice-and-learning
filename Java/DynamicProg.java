import java.util.*;
import java.io.*;

public class DynamicProg{
    public static void main(String[] args)throws IOException{
        BufferedReader bf = new BufferedReader(new InputStreamReader(System.in));
        int n = Integer.parseInt(bf.readLine().trim());
        int amount = Integer.parseInt(bf.readLine().trim());
        int[] coins = new int[n];
        for(int i = 0; i<coins.length; i++){
            coins[i] = Integer.parseInt(bf.readLine().trim());
        }
        int[] dp = new int[amount + 1];
        
        int infi = Integer.MAX_VALUE / 2;
        Arrays.fill(dp, infi);
	dp[0] = 0;
        
        for(int c : coins){
            for(int v = c; v <= amount; v++){
                dp[v] = Math.min(dp[v], dp[v-c] + 1);
            }
        }
        System.out.println(dp[amount] >= infi? -1 : dp[amount]);
    }
}