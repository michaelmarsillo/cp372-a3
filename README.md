# CP372 Assignment 3 - Policy-Based Link State Routing

This is my implementation of a policy-enforced Link State routing algorithm for CP372. The program computes forwarding tables for all non-gateway routers in an autonomous system, where every path to a gateway must pass through a designated Security Agent (SA) router.

![-----------------------------------------------------](https://raw.githubusercontent.com/andreasbm/readme/master/assets/lines/rainbow.png)

## How to Compile

```bash
javac RouteToGateway.java
```

## Running

```bash
java RouteToGateway < input.txt
```

### Input Format

```
n
<n x n adjacency matrix>
<gateway routers (space separated)>
<SA router index>
```

- `-1` means no edge, all indices are 1-based

## Algorithm

Each path is split into two legs: `src -> SA -> gateway`. Two runs of Dijkstra solve this — one on the original graph from SA, one on the transposed graph from SA. Gateways are treated as sinks in both runs to enforce the policy. If equal-cost paths exist, all next hops are listed (e.g. `2,3`).

## Author

- [Michael Marsillo](https://github.com/michaelmarsillo)
