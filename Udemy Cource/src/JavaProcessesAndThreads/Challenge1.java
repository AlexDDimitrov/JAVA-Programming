package JavaProcessesAndThreads;

import java.sql.SQLOutput;

public class Challenge1 {

    private static class ChallengeThread extends Thread {
        @Override
        public void run() {
            for (int i = 0; i < 10; i+=2) {
                System.out.println(i);
            }
        }
    }

    private static class ChallengeThread2 implements Runnable {
        @Override
        public void run() {
            for (int i = 1; i < 11; i+=2) {
                System.out.println(i);
            }
        }
    }

    static void main(String[] args) {
        ChallengeThread challengeThread = new ChallengeThread();
        Thread challengeThread2 = new Thread(new ChallengeThread2());

        challengeThread.start();
        challengeThread2.start();
    }
}
