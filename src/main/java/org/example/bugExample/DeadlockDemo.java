package org.example.bugExample;

/** 死锁：两个线程以相反的顺序拿两把锁。 */

/**
 * 排查
 * jps -l
 * jstack <进程号>
 */
public class DeadlockDemo {
    static final Object ORDER_LOCK = new Object();
    static final Object STOCK_LOCK = new Object();

    public static void main(String[] args) {
        new Thread(()->lockBoth(ORDER_LOCK,STOCK_LOCK),"create-order").start();
        new Thread(()->lockBoth(STOCK_LOCK,ORDER_LOCK),"cancel-order").start();
        //让两个线程拿锁的顺序一样，就不会死锁了
        //new Thread(()->lockBoth(ORDER_LOCK,STOCK_LOCK),"cancel-order").start();
    }

    static void lockBoth(Object first,Object second){
        String name = Thread.currentThread().getName();
        synchronized (first){
            System.out.println(name + " 拿到第一把锁");
            sleep(500);// 保证对方也拿到它的第一把锁
            synchronized (second){
                System.out.println(name + " 拿到两把锁，执行完成");
            }
        }
    }

    static void sleep(long ms){
        try {
            Thread.sleep(ms);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
