package org.example.threadpool;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadPoolBase {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        AtomicInteger seq = new AtomicInteger(1);
        ThreadPoolExecutor pool  = new ThreadPoolExecutor(
                50,
                100,
                60, TimeUnit.SECONDS,
                new ArrayBlockingQueue<>(100),
                r->new Thread(r,"llm-call-" + seq.incrementAndGet()),//给线程起名
                new ThreadPoolExecutor.AbortPolicy()
        );
        try{
            pool.execute(()-> System.out.println(Thread.currentThread().getName()));
        }catch (RejectedExecutionException e){
            System.out.println("任务被拒绝");
        }

        pool.shutdown();

    }
}
