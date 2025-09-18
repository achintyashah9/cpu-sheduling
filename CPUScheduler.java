package cpuscheduler;

import java.util.*;

/**
 * Process class to represent individual processes
 * @author Achintya Shah
 */
class Process {
    String name;
    int arrivalTime;
    int burstTime;
    int priority;
    int waitingTime;
    int turnaroundTime;
    int finishTime;
    int remainingTime;

    public Process(String name, int arrivalTime, int burstTime) {
        this.name = name;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
        this.priority = 0;
        this.waitingTime = 0;
        this.turnaroundTime = 0;
        this.finishTime = 0;
    }

    public Process(String name, int arrivalTime, int burstTime, int priority) {
        this(name, arrivalTime, burstTime);
        this.priority = priority;
    }

    public void reset() {
        this.remainingTime = this.burstTime;
        this.waitingTime = 0;
        this.turnaroundTime = 0;
        this.finishTime = 0;
    }
}

/**
 * Main CPU Scheduler implementing multiple scheduling algorithms
 * @author Achintya Shah
 */
public class CPUScheduler {
    private List<Process> processes;
    private List<String> executionOrder;
    private double averageWaitingTime;
    private double averageTurnaroundTime;
    private int contextSwitches;

    public CPUScheduler() {
        this.processes = new ArrayList<>();
        this.executionOrder = new ArrayList<>();
        this.averageWaitingTime = 0.0;
        this.averageTurnaroundTime = 0.0;
        this.contextSwitches = 0;
    }

    public void addProcess(Process process) {
        processes.add(process);
    }

    /**
     * First Come First Serve (FCFS) - Non-preemptive
     */
    public void fcfs() {
        resetProcesses();
        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));

        int currentTime = 0;
        for (Process process : processes) {
            if (currentTime < process.arrivalTime) {
                currentTime = process.arrivalTime;
            }

            process.waitingTime = currentTime - process.arrivalTime;
            currentTime += process.burstTime;
            process.finishTime = currentTime;
            process.turnaroundTime = process.finishTime - process.arrivalTime;

            executionOrder.add(process.name);
        }

        calculateAverages();
        System.out.println("\n=== FCFS (First Come First Serve) Results ===");
        displayResults();
    }

    /**
     * Shortest Job First (SJF) - Non-preemptive
     */
    public void sjf() {
        resetProcesses();
        List<Process> completed = new ArrayList<>();
        List<Process> ready = new ArrayList<>();

        int currentTime = 0;
        int totalProcesses = processes.size();

        while (completed.size() < totalProcesses) {
            // Add arrived processes to ready queue
            for (Process p : processes) {
                if (p.arrivalTime <= currentTime && !ready.contains(p) && !completed.contains(p)) {
                    ready.add(p);
                }
            }

            if (ready.isEmpty()) {
                currentTime++;
                continue;
            }

            // Find process with shortest burst time
            Process shortestJob = ready.get(0);
            for (Process p : ready) {
                if (p.burstTime < shortestJob.burstTime) {
                    shortestJob = p;
                }
            }

            shortestJob.waitingTime = currentTime - shortestJob.arrivalTime;
            currentTime += shortestJob.burstTime;
            shortestJob.finishTime = currentTime;
            shortestJob.turnaroundTime = shortestJob.finishTime - shortestJob.arrivalTime;

            ready.remove(shortestJob);
            completed.add(shortestJob);
            executionOrder.add(shortestJob.name);
        }

        calculateAverages();
        System.out.println("\n=== SJF (Shortest Job First) Results ===");
        displayResults();
    }

    /**
     * Shortest Remaining Time First (SRTF) - Preemptive SJF
     */
    public void srtf() {
        resetProcesses();
        List<Process> completed = new ArrayList<>();
        List<Process> ready = new ArrayList<>();

        int currentTime = 0;
        int totalProcesses = processes.size();
        Process currentProcess = null;
        String lastProcess = "";

        while (completed.size() < totalProcesses) {
            // Add arrived processes to ready queue
            for (Process p : processes) {
                if (p.arrivalTime <= currentTime && !ready.contains(p) && !completed.contains(p)) {
                    ready.add(p);
                }
            }

            if (ready.isEmpty()) {
                currentTime++;
                continue;
            }

            // Find process with shortest remaining time
            Process shortestRemaining = ready.get(0);
            for (Process p : ready) {
                if (p.remainingTime < shortestRemaining.remainingTime) {
                    shortestRemaining = p;
                }
            }

            // Check for context switch
            if (currentProcess != shortestRemaining) {
                if (currentProcess != null && !lastProcess.equals(shortestRemaining.name)) {
                    contextSwitches++;
                }
                currentProcess = shortestRemaining;
                lastProcess = shortestRemaining.name;
                executionOrder.add(shortestRemaining.name);
            }

            currentProcess.remainingTime--;
            currentTime++;

            if (currentProcess.remainingTime == 0) {
                currentProcess.finishTime = currentTime;
                currentProcess.turnaroundTime = currentProcess.finishTime - currentProcess.arrivalTime;
                currentProcess.waitingTime = currentProcess.turnaroundTime - currentProcess.burstTime;

                ready.remove(currentProcess);
                completed.add(currentProcess);
                currentProcess = null;
            }
        }

        calculateAverages();
        System.out.println("\n=== SRTF (Shortest Remaining Time First) Results ===");
        displayResults();
    }

    /**
     * Round Robin - Preemptive with time quantum
     */
    public void roundRobin(int timeQuantum) {
        resetProcesses();
        Queue<Process> readyQueue = new LinkedList<>();
        List<Process> completed = new ArrayList<>();

        int currentTime = 0;
        int totalProcesses = processes.size();

        // Sort by arrival time
        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));

        // Add first arrived process
        for (Process p : processes) {
            if (p.arrivalTime <= currentTime) {
                readyQueue.offer(p);
            }
        }

        while (completed.size() < totalProcesses) {
            if (readyQueue.isEmpty()) {
                currentTime++;
                // Add newly arrived processes
                for (Process p : processes) {
                    if (p.arrivalTime <= currentTime && !readyQueue.contains(p) && !completed.contains(p)) {
                        readyQueue.offer(p);
                    }
                }
                continue;
            }

            Process currentProcess = readyQueue.poll();
            executionOrder.add(currentProcess.name);

            int executionTime = Math.min(timeQuantum, currentProcess.remainingTime);
            currentProcess.remainingTime -= executionTime;
            currentTime += executionTime;

            // Add newly arrived processes during execution
            for (Process p : processes) {
                if (p.arrivalTime <= currentTime && !readyQueue.contains(p) && 
                    !completed.contains(p) && p != currentProcess) {
                    readyQueue.offer(p);
                }
            }

            if (currentProcess.remainingTime > 0) {
                readyQueue.offer(currentProcess); // Re-add to queue
                contextSwitches++;
            } else {
                currentProcess.finishTime = currentTime;
                currentProcess.turnaroundTime = currentProcess.finishTime - currentProcess.arrivalTime;
                currentProcess.waitingTime = currentProcess.turnaroundTime - currentProcess.burstTime;
                completed.add(currentProcess);
            }
        }

        calculateAverages();
        System.out.println("\n=== Round Robin (Time Quantum = " + timeQuantum + ") Results ===");
        displayResults();
    }

    /**
     * Improved Round Robin with dynamic time quantum
     * Time quantum is calculated as average of burst times
     */
    public void improvedRoundRobin() {
        resetProcesses();

        // Calculate dynamic time quantum as average of burst times
        int totalBurstTime = processes.stream().mapToInt(p -> p.burstTime).sum();
        int dynamicQuantum = Math.max(1, totalBurstTime / processes.size());

        System.out.println("Dynamic Time Quantum calculated: " + dynamicQuantum);

        Queue<Process> readyQueue = new LinkedList<>();
        List<Process> completed = new ArrayList<>();

        int currentTime = 0;
        int totalProcesses = processes.size();

        // Sort by arrival time
        processes.sort(Comparator.comparingInt(p -> p.arrivalTime));

        while (completed.size() < totalProcesses) {
            // Add arrived processes to ready queue
            for (Process p : processes) {
                if (p.arrivalTime <= currentTime && !readyQueue.contains(p) && !completed.contains(p)) {
                    readyQueue.offer(p);
                }
            }

            if (readyQueue.isEmpty()) {
                currentTime++;
                continue;
            }

            Process currentProcess = readyQueue.poll();
            executionOrder.add(currentProcess.name);

            int executionTime = Math.min(dynamicQuantum, currentProcess.remainingTime);
            currentProcess.remainingTime -= executionTime;
            currentTime += executionTime;

            // Add newly arrived processes during execution
            for (Process p : processes) {
                if (p.arrivalTime <= currentTime && !readyQueue.contains(p) && 
                    !completed.contains(p) && p != currentProcess) {
                    readyQueue.offer(p);
                }
            }

            if (currentProcess.remainingTime > 0) {
                readyQueue.offer(currentProcess);
                contextSwitches++;
            } else {
                currentProcess.finishTime = currentTime;
                currentProcess.turnaroundTime = currentProcess.finishTime - currentProcess.arrivalTime;
                currentProcess.waitingTime = currentProcess.turnaroundTime - currentProcess.burstTime;
                completed.add(currentProcess);
            }
        }

        calculateAverages();
        System.out.println("\n=== Improved Round Robin Results ===");
        displayResults();
    }

    /**
     * Priority Scheduling - Non-preemptive
     */
    public void priorityNonPreemptive() {
        resetProcesses();
        List<Process> completed = new ArrayList<>();
        List<Process> ready = new ArrayList<>();

        int currentTime = 0;
        int totalProcesses = processes.size();

        while (completed.size() < totalProcesses) {
            // Add arrived processes to ready queue
            for (Process p : processes) {
                if (p.arrivalTime <= currentTime && !ready.contains(p) && !completed.contains(p)) {
                    ready.add(p);
                }
            }

            if (ready.isEmpty()) {
                currentTime++;
                continue;
            }

            // Find highest priority process (lower number = higher priority)
            Process highestPriority = ready.get(0);
            for (Process p : ready) {
                if (p.priority < highestPriority.priority) {
                    highestPriority = p;
                }
            }

            highestPriority.waitingTime = currentTime - highestPriority.arrivalTime;
            currentTime += highestPriority.burstTime;
            highestPriority.finishTime = currentTime;
            highestPriority.turnaroundTime = highestPriority.finishTime - highestPriority.arrivalTime;

            ready.remove(highestPriority);
            completed.add(highestPriority);
            executionOrder.add(highestPriority.name);
        }

        calculateAverages();
        System.out.println("\n=== Priority Non-Preemptive Results ===");
        displayResults();
    }

    private void resetProcesses() {
        executionOrder.clear();
        contextSwitches = 0;
        for (Process p : processes) {
            p.reset();
        }
    }

    private void calculateAverages() {
        int totalWaiting = processes.stream().mapToInt(p -> p.waitingTime).sum();
        int totalTurnaround = processes.stream().mapToInt(p -> p.turnaroundTime).sum();

        averageWaitingTime = (double) totalWaiting / processes.size();
        averageTurnaroundTime = (double) totalTurnaround / processes.size();
    }

    private void displayResults() {
        System.out.println("Process\tArrival\tBurst\tWaiting\tTurnaround\tFinish");
        System.out.println("-------\t-------\t-----\t-------\t----------\t------");

        for (Process p : processes) {
            System.out.printf("%s\t%d\t%d\t%d\t%d\t\t%d\n", 
                p.name, p.arrivalTime, p.burstTime, 
                p.waitingTime, p.turnaroundTime, p.finishTime);
        }

        System.out.printf("\nAverage Waiting Time: %.2f\n", averageWaitingTime);
        System.out.printf("Average Turnaround Time: %.2f\n", averageTurnaroundTime);
        System.out.printf("Context Switches: %d\n", contextSwitches);
        System.out.println("Execution Order: " + String.join(" -> ", executionOrder));
    }

    /**
     * Main method to demonstrate all scheduling algorithms
     */
    public static void main(String[] args) {
        CPUScheduler scheduler = new CPUScheduler();

        // Add sample processes
        scheduler.addProcess(new Process("P1", 0, 8, 2));
        scheduler.addProcess(new Process("P2", 1, 4, 1));
        scheduler.addProcess(new Process("P3", 2, 9, 3));
        scheduler.addProcess(new Process("P4", 3, 5, 2));
        scheduler.addProcess(new Process("P5", 4, 2, 1));

        System.out.println("CPU Scheduler Implementation by Achintya Shah");
        System.out.println("=============================================\n");

        System.out.println("Sample Processes:");
        System.out.println("Process\tArrival\tBurst\tPriority");
        System.out.println("-------\t-------\t-----\t--------");
        for (Process p : scheduler.processes) {
            System.out.printf("%s\t%d\t%d\t%d\n", p.name, p.arrivalTime, p.burstTime, p.priority);
        }

        // Run all scheduling algorithms
        scheduler.fcfs();
        scheduler.sjf();
        scheduler.srtf();
        scheduler.roundRobin(3);
        scheduler.improvedRoundRobin();
        scheduler.priorityNonPreemptive();

        System.out.println("\n=== Algorithm Comparison ===");
        System.out.println("All scheduling algorithms have been demonstrated!");
        System.out.println("The Improved Round Robin uses dynamic time quantum for better performance.");
    }
}