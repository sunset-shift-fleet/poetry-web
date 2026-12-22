package org.xinyo.domain;

import org.junit.Assert;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class DomainCharacterizationTest {

    private static Object sample(Class<?> t) {
        if (t == Integer.class) return 7;
        if (t == String.class) return "s";
        if (t == List.class) return new ArrayList<Object>(Arrays.asList("x"));
        throw new IllegalStateException(t.toString());
    }

    private void roundTrip(Class<?> c) throws Exception {
        Object o = c.newInstance();
        int n = 0;
        for (Field f : c.getDeclaredFields()) {
            String cap = Character.toUpperCase(f.getName().charAt(0)) + f.getName().substring(1);
            Method set = c.getMethod("set" + cap, f.getType());
            Method get = c.getMethod("get" + cap);
            Assert.assertNull(c + "." + f.getName(), get.invoke(o));
            Object v = sample(f.getType());
            set.invoke(o, v);
            Assert.assertSame(v, get.invoke(o));
            n++;
        }
        Assert.assertTrue(n > 0);
    }

    @Test
    public void accessors() throws Exception {
        for (Class<?> c : new Class<?>[]{Author.class, BaseWeb.class, DailyPoetry.class, FullPoetry.class,
                Poetry.class, PoetryBean.class, SearchResult.class, ShangXi.class, ShangXiBean.class,
                TagRelation.class, User.class}) {
            roundTrip(c);
        }
    }

    @Test
    public void poetryIdConstructor() {
        Assert.assertEquals(Integer.valueOf(3), new Poetry(3).getId());
        Assert.assertNull(new Poetry().getId());
    }

    @Test
    public void fullPoetryInheritsPoetry() {
        FullPoetry f = new FullPoetry();
        f.setTitle("t");
        f.setTitleSp("sp");
        Assert.assertEquals("t", f.getTitle());
        Assert.assertEquals("sp", f.getTitleSp());
    }

    @Test
    public void poetryBeanEmptyParagraphsLeavesContentNull() {
        Poetry p = new Poetry(1);
        p.setAuthor("a");
        p.setAuthorId(2);
        p.setDynasty("d");
        p.setStyle(3);
        p.setKeywords("[\"k\"]");
        PoetryBean b = new PoetryBean(p);
        Assert.assertNull(b.getContentList());
        Assert.assertNull(b.getTags());
        Assert.assertEquals("a", b.getAuthor());
        Assert.assertEquals(Integer.valueOf(2), b.getAuthorId());
        Assert.assertEquals("d", b.getDynasty());
        Assert.assertEquals(Integer.valueOf(3), b.getStyle());
    }

    @Test
    public void shangXiBeanFromShangXi() {
        ShangXi s = new ShangXi();
        s.setId("i");
        s.setAuthor("a");
        s.setPoetryId(4);
        s.setSource("src");
        s.setContent("c1\nc2");
        ShangXiBean b = new ShangXiBean(s);
        Assert.assertEquals("i", b.getId());
        Assert.assertEquals("a", b.getAuthor());
        Assert.assertEquals(Integer.valueOf(4), b.getPoetryId());
        Assert.assertEquals("src", b.getSource());
        Assert.assertEquals(Arrays.asList("c1", "c2"), b.getContentList());
        s.setContent("");
        Assert.assertNull(new ShangXiBean(s).getContentList());
    }
}
