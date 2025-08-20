package com.sankuai.sailortrade.address.server.distance;

import com.util.LBSUtil;
import org.junit.Assert;
import org.junit.Test;

public class TestDistanceLBSUtils {

    private double[] sourceLbs = new double[]{40.0229, 126.472021};
    private double[][] in300Lbs = new double[][]{{40.0241, 126.472562}, {40.0235, 126.473098}, {40.0239, 126.471525} };
    private double[][] from300to500 = new double[][]{{40.0255, 126.472821}, {40.0254, 126.472820}, {40.0253, 126.472819}
    };
    private double[][] from500to1km = new double[][]{{40.0275, 126.473121}, {40.0274, 126.473120}, {40.0273, 126.473119} };
    private double[][] out1km = new double[][]{{40.0295, 126.473421}, {40.0294, 126.473420}, {40.0293, 126.473419} };


    @Test
    public void testDistanceLBSUtils() {
        // inner 300m
        assertDistance(sourceLbs, in300Lbs, null, 300);

        // 300m< x < 500m
        assertDistance(sourceLbs, from300to500, 300, 500);

        // 300m< x < 500m
        assertDistance(sourceLbs, from500to1km, 500, 1000);

        // x > 1000m
        assertDistance(sourceLbs, out1km, 1000, null);

    }

    protected void assertDistance(double[] src, double[][] dest, Integer largerThan, Integer lessThan) {
        double lat = src[0];
        double lng = src[1];

        for (int idx = 0; idx < dest.length; idx++) {
            double lat2 = dest[idx][0];
            double lng2 = dest[idx][1];
            double distance = LBSUtil.getPolylineDistance(lng, lat, lng2, lat2);
            if (lessThan != null) {
                Assert.assertTrue(
                        String.format("[idx=%d] distance should less than %d, but distance=%.4f",
                                idx, lessThan, distance), distance < lessThan);
            }

            if (largerThan != null) {
                Assert.assertTrue(
                        String.format("[idx=%d] distance should larger than %d, but distance=%.4f",
                                idx, largerThan, distance), distance > largerThan);
            }

        }
    }
}
