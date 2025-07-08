package com.example.quickcash3130.util;

import android.util.Log;

import androidx.annotation.NonNull;

import com.example.quickcash3130.Models.JobData;
import com.example.quickcash3130.controller.location.LocationConverterManager;
import com.google.android.gms.maps.model.LatLng;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * class defines the key that is used to sort the jobs by distance, caching the expensive
 *    distance calculation to try improving performance
 */
public final class JobDistanceSortKey {

    private final JobData job;
    private final double distance;

    private JobDistanceSortKey(JobData job, double distance) {
        this.job = job;
        this.distance = distance;
    }

    /**
     * method sorts a list of jobs in place by their distance to a given location, by closeness
     * any jobs without a stored location will be placed after jobs with stored locations
     * @param jobList the list of jobs to sort
     * @param latLng the location to sort the jobs based on
     */
    public static void sort(List<JobData> jobList, @NonNull LatLng latLng) {
        // since calculating distance is expensive, cache these computations
        List<JobDistanceSortKey> jobsDistanceSortKeys = new ArrayList<>(jobList.size());
        for (JobData job : jobList) {
            LatLng jobLatLng = job.getLatLng();
            double distance = jobLatLng == null
                    ? Double.POSITIVE_INFINITY
                    : LocationConverterManager.calculateDistanceKm(jobLatLng, latLng);
            jobsDistanceSortKeys.add(new JobDistanceSortKey(job, distance));
        }

        jobsDistanceSortKeys.sort(Comparator.comparingDouble(o -> o.distance));

        for (int i = 0; i < jobList.size(); i++) {
            jobList.set(i, jobsDistanceSortKeys.get(i).job);
        }
    }
}
