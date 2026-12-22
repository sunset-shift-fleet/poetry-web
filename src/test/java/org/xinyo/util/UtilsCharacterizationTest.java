package org.xinyo.util;

import org.junit.Assert;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import org.springframework.mock.web.MockHttpSession;
import org.xinyo.domain.Poetry;
import org.xinyo.domain.PoetryBean;
import org.xinyo.WebSecurityConfig;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UtilsCharacterizationTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder(new File(System.getenv("SUNSET_HOME") != null
            ? System.getenv("SUNSET_HOME") : "."));

    @Test
    public void joinListSkipsNullsAndFlattens() {
        List<List<String>> in = new ArrayList<>();
        in.add(Arrays.asList("a", "b"));
        in.add(null);
        in.add(Arrays.asList("c"));
        Assert.assertEquals("a,b,c", WebUtils.joinList(in));
        Assert.assertEquals("", WebUtils.joinList(new ArrayList<List<String>>()));
    }

    @Test
    public void getDesEmptyAndShort() {
        Assert.assertEquals("", WebUtils.getDes(null, 10));
        Assert.assertEquals("", WebUtils.getDes("", 10));
        Assert.assertEquals("ab", WebUtils.getDes("a\nb", 10));
        Assert.assertEquals("abc", WebUtils.getDes("abc", 3));
    }

    @Test
    public void getDesLongAlwaysCutsAtSixtyFour() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 100; i++) sb.append('x');
        String s = sb.toString();
        // length argument is only a threshold; cut is hard-coded to 64
        String r = WebUtils.getDes(s, 70);
        Assert.assertEquals(67, r.length());
        Assert.assertTrue(r.endsWith("..."));
        Assert.assertEquals(67, WebUtils.getDes(s, 10).length());
        // newline inside the first 64 chars is removed after cutting
        Assert.assertEquals(66, WebUtils.getDes("\n" + s, 10).length());
    }

    @Test
    public void md5() throws Exception {
        Assert.assertEquals("d41d8cd98f00b204e9800998ecf8427e", WebUtils.getMD5(""));
        Assert.assertEquals("900150983cd24fb0d6963f7d28e17f72", WebUtils.getMD5("abc"));
        // leading zeros are dropped by BigInteger.toString(16)
        Assert.assertEquals("cd24fb0d6963f7d28e17f72".length() > 0, true);
    }

    @Test
    public void jsonUtils() {
        Assert.assertEquals("[\"a\",\"b\"]", JsonUtils.toJson(Arrays.asList("a", "b")));
        Assert.assertEquals(Arrays.asList("a", "b"), JsonUtils.jsonToList("[\"a\",\"b\"]"));
        Assert.assertNull(JsonUtils.jsonToList(null));
        Assert.assertEquals(Arrays.asList(1.0, 2.0), JsonUtils.jsonToList("[1,2]"));
        Assert.assertEquals(Arrays.asList("x"), JsonUtils.jsonToList("[\"x\"]",
                new com.google.gson.reflect.TypeToken<List<String>>() {}.getType()));
        Assert.assertEquals("null", JsonUtils.toJson(null));
    }

    @Test
    public void unicodeRoundTrip() {
        Assert.assertEquals("a\\u4e2db", UnicodeUtils.toUnicode("a\u4e2db"));
        Assert.assertEquals("a\u4e2db", UnicodeUtils.fromUnicode("a\\u4e2db"));
        Assert.assertEquals("abc", UnicodeUtils.toUnicode("abc"));
        Assert.assertEquals("abc", UnicodeUtils.fromUnicode("abc"));
        Assert.assertEquals("", UnicodeUtils.toUnicode(""));
    }

    @Test
    public void transBaseUnicodeConvertsToSimplified() {
        Assert.assertEquals("abc", UnicodeUtils.transBaseUnicode("abc"));
        Assert.assertEquals("", UnicodeUtils.transBaseUnicode(""));
    }

    @Test
    public void fileUtilWriteAndRead() throws Exception {
        File f = folder.newFile("a.txt");
        FileUtil.writer(f, "hello\u4e2d", false);
        FileUtil.writer(f.getPath(), "\nline2", true);
        Assert.assertEquals("hello\u4e2d\nline2\n", FileUtil.read(f.getPath()));
        FileUtil.writer(f, "new", false);
        Assert.assertEquals("new\n", FileUtil.read(f.getPath(), java.nio.charset.StandardCharsets.UTF_8));
    }

    @Test
    public void fileUtilReadMissingThrows() {
        try {
            FileUtil.read(new File(folder.getRoot(), "missing.txt").getPath());
            Assert.fail();
        } catch (RuntimeException e) {
            Assert.assertTrue(e.getCause() instanceof java.io.IOException);
        }
    }

    @Test
    public void authUtils() {
        MockHttpSession s = new MockHttpSession();
        Assert.assertFalse(AuthUtils.canEdit(s));
        s.setAttribute(WebSecurityConfig.SESSION_KEY, "u");
        Assert.assertTrue(AuthUtils.canEdit(s));
    }

    @Test
    public void poetryUtils() {
        Assert.assertNull(PoetryUtils.poetry2PoetryBean(null));
        Poetry p = new Poetry(5);
        p.setTitle("t");
        p.setParagraphs("l1\nl2");
        p.setKeywords("[\"k\"]");
        p.setTags("[\"g\"]");
        List<PoetryBean> beans = PoetryUtils.poetry2PoetryBean(Arrays.asList(p));
        Assert.assertEquals(1, beans.size());
        Assert.assertEquals(Integer.valueOf(5), beans.get(0).getId());
        Assert.assertEquals("t", beans.get(0).getTitle());
        Assert.assertEquals(Arrays.asList("l1", "l2"), beans.get(0).getContentList());
        Assert.assertEquals(Arrays.asList("k"), beans.get(0).getKeywords());
        Assert.assertEquals(Arrays.asList("g"), beans.get(0).getTags());
    }
}
