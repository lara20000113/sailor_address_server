package com.sankuai.sailortrade.address.server.utils;

/**
 * 根据经纬度，大致计算是否大于某个距离，单位米。
 *
 * latitude 纬度
 * longitude 经度
 *
 * 对于经度：纬度越大，相同经度间隔，实际距离越小。
 * 北纬 63 度，格陵兰岛南端。经度每隔 0.001 度，实际距离 50 米。
 * 北纬 0 度，经度每隔 0.001 度，实际距离 111 米。
 * 对于纬度：无论经度，纬度每隔 0.001 度，实际距离 111 米。
 *
 * 使用方法：
 *
 * // 初始化对象，用来估算距离是否超过 100 米。
 * ApproximateGreaterThanDistance approximateGreaterThanDistance = new ApproximateGreaterThanDistance(lat1, 100);
 *
 * // 下面返回两个地理坐标之间距离，估算值，是否超过了 100 米。
 * boolean isGreaterThan = approximateGreaterThanDistance.isGreaterThanDistance(lat1, lng1, lat2, lng2);
 *
 * @author zhangxingye 2018-02-11
 */
public class ApproximateGreaterThanDistance {

    /**
     * 大于的距离，单位米
     */
    protected double metres;

    /**
     * 所处的纬度地区。
     * 因为不同的纬度，相同距离，经度相差不同。
     * 需要根据所处的纬度，动态计算。
     */
    protected double locationLatitude;

    /**
     * 大于的距离，纬度差值。初始化为正数。
     */
    protected double metresLatitudeDiff;

    /**
     * 大于的距离，经度差值。初始化为正数。
     */
    protected double metresLongitudeDiff;


    public ApproximateGreaterThanDistance(double locationLatitude,
                                          double metres) {

        this.locationLatitude = locationLatitude;
        this.metres = metres;
        init();
    }


    public boolean isGreaterThanDistance(double lat1, double lng1,
                                         double lat2, double lng2) {

        // 先判断经度.
        double lngDiff = (lng1 > lng2) ? (lng1 - lng2) : (lng2 - lng1);
        if (lngDiff > metresLongitudeDiff) {
            return true;
        }

        // 再判断纬度
        double latDiff = (lat1 > lat2) ? (lat1 - lat2) : (lat2 - lat1);
        if (latDiff > metresLatitudeDiff) {
            return true;
        }

        return false;
    }



    private double getLongitudeMetresDiffByLatitude(double latitude) {

        if (latitude < 0) {
            latitude = 0 - latitude;
        }

        /**
         * 这里返回的值，偏小取值。
         * 在计算经度差值时，会除以这个值，再乘以 0.001.
         * 这样，这里偏小的话，计算出的判断用的差值就会偏大。
         * 举个例子：大致比较时，实际想判断距离超过100米，但用的是超过 110 米。
         * 所以，判断尺度更宽容一些。
         */
        if (latitude < 20) {
            return 104;
        } else if (latitude < 25) {
            return 100;
        } else if (latitude < 30) {
            return 96;
        } else if (latitude < 35) {
            return 91;
        } else if (latitude < 40) {
            return 85;
        } else if (latitude < 45) {
            return 78;
        } else if (latitude < 50) {
            return 71;
        } else if (latitude < 55) {
            return 63;
        } else if (latitude < 60) {
            return 55;
        } else if (latitude < 70) {
            return 38;
        } else {
            return 38;
        }

    }



    private void init() {

        metresLatitudeDiff = (metres / 104) * 0.001; // 这里使用104，判断尺度更宽容
        metresLongitudeDiff = (metres / getLongitudeMetresDiffByLatitude(locationLatitude)) * 0.001;

        if (metresLatitudeDiff < 0) {
            metresLatitudeDiff = 0 - metresLatitudeDiff;
        }

        if (metresLongitudeDiff < 0) {
            metresLongitudeDiff = 0 - metresLongitudeDiff;
        }
    }


}
