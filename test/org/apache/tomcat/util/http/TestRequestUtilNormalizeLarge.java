/*
 * Licensed to the Apache Software Foundation (ASF) under one or more
 * contributor license agreements.  See the NOTICE file distributed with
 * this work for additional information regarding copyright ownership.
 * The ASF licenses this file to You under the Apache License, Version 2.0
 * (the "License"); you may not use this file except in compliance with
 * the License.  You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.apache.tomcat.util.http;

import org.junit.Assert;
import org.junit.Test;

/*
 * Normalization of long runs of '/', "/./" and "/../" must be linear rather than O(n^2).
 */
public class TestRequestUtilNormalizeLarge {

    private static final int COUNT = 200000;


    private static String repeat(String s, int count) {
        StringBuilder sb = new StringBuilder(s.length() * count);
        for (int i = 0; i < count; i++) {
            sb.append(s);
        }
        return sb.toString();
    }


    @Test(timeout = 10000)
    public void testLongSlashRun() {
        Assert.assertEquals("/a/b", RequestUtil.normalize("/a" + repeat("/", COUNT) + "b"));
    }


    @Test(timeout = 10000)
    public void testManyDotSegments() {
        Assert.assertEquals("/a/b", RequestUtil.normalize("/a" + repeat("/.", COUNT) + "/b"));
    }


    @Test(timeout = 10000)
    public void testManyDotDotSegments() {
        Assert.assertEquals("/a/b", RequestUtil.normalize("/a" + repeat("/x/..", COUNT) + "/b"));
    }


    @Test(timeout = 10000)
    public void testManyDotDotSegmentsOutsideContext() {
        Assert.assertNull(RequestUtil.normalize(repeat("/x", COUNT) + repeat("/..", COUNT + 1)));
    }


    @Test
    public void testMixed() {
        Assert.assertEquals("/a/c/", RequestUtil.normalize("/a//b/./../c//./"));
        Assert.assertEquals("/", RequestUtil.normalize("/a/.."));
        Assert.assertEquals("/a/", RequestUtil.normalize("/a/./"));
        Assert.assertNull(RequestUtil.normalize("/a/../.."));
    }
}
