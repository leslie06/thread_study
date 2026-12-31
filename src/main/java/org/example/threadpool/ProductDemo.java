package org.example.threadpool;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ProductDemo {
    static long begin;

    public static void main(String[] args) {
        run("10 个线程", 10, false);
        run("1 个线程", 1, false);
        run("1 个线程，库存也加 600ms 超时", 1, true);
    }


    /**
     * 同时查商品（300ms）、库存（400ms）、评价（1500ms），评价超过 600ms 就返回“暂无评价”，最后拼成一句话打印
     * @param title
     * @param threads
     * @param stockTimeout
     */
    static void run(String title,int threads,boolean stockTimeout){
        System.out.println("===" + title);
        ExecutorService pool = Executors.newFixedThreadPool(threads);//仅练习用
        begin = System.currentTimeMillis();

        //1.先全部创建
        CompletableFuture<String> product = CompletableFuture.supplyAsync(() -> call("商品", 300), pool);
        CompletableFuture<String> stock = CompletableFuture.supplyAsync(() -> call("库存", 400), pool);
        if(stockTimeout) {
            stock.completeOnTimeout("库存未知",600, TimeUnit.MILLISECONDS);
        }
        CompletableFuture<String> review = CompletableFuture.supplyAsync(() -> call("评价", 1500), pool)
                .completeOnTimeout("暂无评价", 600, TimeUnit.MILLISECONDS);
        //2.再统一等待
        CompletableFuture.allOf(product,stock,review).join();

        //3.取结果
        log("汇总：" + product.join() + "," + stock.join() + "," + review.join());

        // 等剩下的任务跑完，方便观察它们有没有执行
        pool.shutdown();

        try {
            pool.awaitTermination(5,TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

    }

    static String call(String name,long ms){
        log(name + " 开始执行");
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        log(name + " 执行完");
        return name;
    }

    static void log(String s){
        System.out.println((System.currentTimeMillis() - begin) + "ms " + s);
    }
}
