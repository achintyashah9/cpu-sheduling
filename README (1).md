# CPU Scheduler

**By Achintya Shah**

A comprehensive CPU scheduling simulator implemented in Java that demonstrates various scheduling algorithms including an improved Round Robin algorithm with dynamic time quantum calculation.

## Background

CPU scheduling is a fundamental aspect of operating systems that determines the order in which processes are executed by the CPU. This project implements multiple scheduling algorithms to compare their performance characteristics, including average waiting time, turnaround time, and context switching overhead.

The implementation focuses on both preemptive and non-preemptive scheduling methods, with a special emphasis on an improved Round Robin algorithm that dynamically calculates the time quantum based on the average burst time of processes.

## Features

### Implemented Algorithms

- **FCFS (First Come First Serve)** - Non-preemptive scheduling based on arrival time
- **SJF (Shortest Job First)** - Non-preemptive scheduling that prioritizes shorter jobs
- **SRTF (Shortest Remaining Time First)** - Preemptive version of SJF
- **Round Robin** - Preemptive scheduling with fixed time quantum
- **Improved Round Robin** - Enhanced version with dynamic time quantum calculation
- **Priority Scheduling** - Non-preemptive scheduling based on process priorities

### Key Features

- **Dynamic Time Quantum**: The improved Round Robin algorithm calculates optimal time quantum as the average of all process burst times
- **Context Switch Tracking**: Monitors the number of context switches for performance analysis
- **Comprehensive Metrics**: Calculates waiting time, turnaround time, and finish time for each process
- **Process Management**: Supports processes with arrival time, burst time, and priority attributes
- **Algorithm Comparison**: Runs all algorithms on the same process set for performance comparison

## Implementation Details

- **Core Framework**: Built entirely in Java using object-oriented programming principles
- **Process Class**: Encapsulates process attributes and state management
- **Scheduling Logic**: Each algorithm is implemented as a separate method with optimized logic
- **Performance Metrics**: Automatic calculation of average waiting and turnaround times
- **Execution Tracking**: Records the order of process execution for analysis

## Usage

1. Clone the repository
2. Compile the Java file: `javac CPUScheduler.java`
3. Run the program: `java CPUScheduler`
4. The program will demonstrate all scheduling algorithms with sample processes

## Sample Output

The program provides detailed output for each scheduling algorithm including:
- Process execution table with timing information
- Average waiting and turnaround times
- Number of context switches
- Process execution order

## Technical Highlights

- **Improved Round Robin**: Uses dynamic time quantum = average(burst_times) for better performance
- **Preemptive Scheduling**: Implements proper context switching for SRTF and Round Robin
- **Non-Preemptive Scheduling**: Handles FCFS, SJF, and Priority scheduling without interruption
- **Performance Analysis**: Comprehensive comparison of algorithm efficiency

This implementation serves as an educational tool for understanding CPU scheduling concepts and comparing the effectiveness of different scheduling strategies in various scenarios.