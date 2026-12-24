package org.example.threadpool;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadPoolDemo {
    public static void main(String[] args) throws InterruptedException {
        BlockingQueue<Runnable> queue = new ArrayBlockingQueue<>(100);
//        BlockingQueue<Runnable> queue = new ArrayBlockingQueue<>(200);
//        BlockingQueue<Runnable> queue = new LinkedBlockingQueue<>();

        int total = 300;
        AtomicInteger seq = new AtomicInteger(1);
        AtomicInteger rejected = new AtomicInteger();
        CountDownLatch latch = new CountDownLatch(total);//等所有任务有结果

        ThreadPoolExecutor pool = new ThreadPoolExecutor(
                50,
                100,
                60, TimeUnit.SECONDS,
                queue,
                r->new Thread(r,"llm-call-" + seq.incrementAndGet()),
                new ThreadPoolExecutor.AbortPolicy()
        );

        long start = System.currentTimeMillis();

        for (int i = 1; i <= total; i++) {
            int id = i;
            try{
                pool.execute(()->{
                    long at = (System.currentTimeMillis() - start) / 1000;
                    System.out.println("第" + at + "秒 开始任务 " + id + " " + Thread.currentThread().getName());
                    try {
                        Thread.sleep(5000); // 假装大模型要 5 秒才返回
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }finally {
                        latch.countDown();
                    }
                });
            }catch (RejectedExecutionException e){
                rejected.incrementAndGet();
                latch.countDown();
            }
        }

        latch.await();
        long seconds = Math.round((System.currentTimeMillis() - start) / 1000.0);
        System.out.println("===========================");
        System.out.println("被拒绝的线程数：" + rejected);
        System.out.println("最多同时存在的线程：" + pool.getLargestPoolSize());
        System.out.println("总共用时：" + seconds);

        pool.shutdown();

    }
}
