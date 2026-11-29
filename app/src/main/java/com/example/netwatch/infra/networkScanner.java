package com.example.netwatch.infra;

import com.example.netwatch.objects.ipv4;
import com.example.netwatch.objects.ipv4Network;

import java.net.InetAddress;
import java.io.IOException;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class networkScanner {

    //? Variables   ______________________________________

    private static final long MAX_ADDRESSES = 65534;

    private static final int DEFAULT_TIMEOUT = 500;
    private static final int DEFAULT_THREADS = 32;
    private static final int BATCH_SIZE = 128;

    //? ================================================

    //! Methods ________________________________________

    public List<ipv4> getAddresses(ipv4Network network) {
        //? Generate all usable addresses from the network

        networkIsValid(network);

        long addressCount = network.getAddressCount();
        addressCountIsValid(addressCount);

        ipv4[] range = network.getRangeArray();

        long first = ipToLong(range[0]);
        long last = ipToLong(range[1]);

        List<ipv4> addresses = new ArrayList<>((int) addressCount);

        for (long current = first; current <= last; current++) {
            addresses.add(longToIpv4(current));
        }

        return addresses;
    }

    public List<ipv4> pingAddresses(
            List<ipv4> addresses,
            int timeout,
            int threadCount
    ) throws InterruptedException {
        //? Check the reachability of each IPv4 address

        addressesAreValid(addresses);
        timeoutIsValid(timeout);
        threadCountIsValid(threadCount);

        List<ipv4> reachableAddresses = new ArrayList<>();

        ExecutorService executor = Executors.newFixedThreadPool(threadCount);

        try {
            //? Process addresses in batches to limit memory usage

            for (int start = 0; start < addresses.size(); start += BATCH_SIZE) {

                int end = Math.min(start + BATCH_SIZE, addresses.size());

                List<Future<ipv4>> futures = new ArrayList<>();

                for (int i = start; i < end; i++) {

                    ipv4 address = addresses.get(i);

                    Callable<ipv4> task = () -> {

                        try {
                            InetAddress inetAddress =
                                    InetAddress.getByName(address.toString());

                            if (inetAddress.isReachable(timeout)) {
                                return address;
                            }

                        } catch (IOException ignored) {
                            //? An unreachable address is not an error
                        }

                        return null;
                    };

                    futures.add(executor.submit(task));
                }

                //? Collect the results of the current batch

                for (Future<ipv4> future : futures) {

                    try {
                        ipv4 result = future.get();

                        if (result != null) {
                            reachableAddresses.add(result);
                        }

                    } catch (ExecutionException e) {
                        //? Ignore a failed reachability task
                    }
                }
            }

        } catch (InterruptedException e) {

            //? Cancel pending tasks when the operation is interrupted

            executor.shutdownNow();
            Thread.currentThread().interrupt();

            throw e;

        } finally {
            executor.shutdown();
        }

        return reachableAddresses;
    }

    public List<ipv4> pingRange(ipv4Network network)
            throws InterruptedException {
        //! Synchronous method , must be called within a secondary thread
        //? Generate and ping all usable addresses in the network

        List<ipv4> addresses = getAddresses(network);

        return pingAddresses(
                addresses,
                DEFAULT_TIMEOUT,
                DEFAULT_THREADS
        );
    }

    //* Internal methods ______________________________

        private long ipToLong(ipv4 address) {

            long result = 0;

            for (Short octet : address.getAddress()) {
                result = (result << 8) | octet;
            }

            return result;
        }

        private ipv4 longToIpv4(long value) {

            Short[] address = new Short[4];

            for (int i = 3; i >= 0; i--) {
                address[i] = (short) (value & 0xFF);
                value >>= 8;
            }

            return new ipv4(address, null);
        }

    //* ================================================

    //; Validators  ______________________________________________________________

    private static void networkIsValid(ipv4Network network) {
        if (network == null) {
            throw new IllegalArgumentException("Network is null");
        }
    }

    private static void addressCountIsValid(long count) {
        if (count < 1 || count > MAX_ADDRESSES) {
            throw new IllegalArgumentException(
                    String.format("Address count %d exceeds the allowed limit", count)
            );
        }
    }

    private static void addressesAreValid(List<ipv4> addresses) {
        if (addresses == null) {
            throw new IllegalArgumentException("Address list is null");
        }

        for (ipv4 address : addresses) {
            if (address == null) {
                throw new IllegalArgumentException("Address list contains null");
            }
        }
    }

    private static void timeoutIsValid(int timeout) {
        if (timeout < 1) {
            throw new IllegalArgumentException("Timeout must be greater than zero");
        }
    }

    private static void threadCountIsValid(int threadCount) {
        if (threadCount < 1 || threadCount > BATCH_SIZE) {
            throw new IllegalArgumentException(
                    String.format("Thread count must be between 1 and %d",BATCH_SIZE)
            );
        }
    }

    //; ==========================================================================
}
