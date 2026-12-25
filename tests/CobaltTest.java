package com.jeremykenedy.cobaltdust;

import java.util.Arrays;
import java.util.Random;

public final class CobaltTest {
  private static void check(boolean condition) {
    if (!condition) throw new AssertionError();
  }

  public static void main(String[] args) {
    String[] values = new String[CobaltOptions.SCHEMA.length];
    for (int row = 0; row < values.length; row++) values[row] = CobaltOptions.SCHEMA[row][2];
    CobaltOptions defaults = new CobaltOptions(values, new Random(1), false);
    check(
        defaults.palette == 0
            && defaults.density == 1
            && defaults.speed == 1
            && defaults.brightness == 1);
    check(!CobaltOptions.supported(null, "random"));
    check(!CobaltOptions.supported("palette", null));
    check(!CobaltOptions.supported("palette", "invalid"));
    check(!CobaltOptions.supported("randomize_all", "random"));
    check(CobaltOptions.supported("randomize_all", "true"));
    check(CobaltOptions.supported("randomize_all", "false"));
    for (int row = 0; row < values.length; row++) {
      String[] spec = CobaltOptions.SCHEMA[row];
      check(CobaltOptions.row(spec[0]) == row);
      for (int option = 3; option < spec.length; option++) {
        values[row] = spec[option];
        check(CobaltOptions.supported(spec[0], values[row]));
        CobaltOptions resolved = new CobaltOptions(values, new Random(1), false);
        check(resolved.speed > 0 && resolved.brightness > 0);
      }
      values[row] = null;
      CobaltOptions fallback = new CobaltOptions(values, new Random(1), false);
      check(fallback.speed > 0);
      values[row] = spec[2];
      check(CobaltOptions.supported(spec[0], "random"));
    }
    Arrays.fill(values, "random");

    values[4] = "on";
    values[5] = CobaltOptions.SCHEMA[5][4];
    CobaltOptions custom = new CobaltOptions(values, new Random(0), false);
    check(custom.flares && !custom.near);
    values[4] = "off";
    values[5] = CobaltOptions.SCHEMA[5][3];
    custom = new CobaltOptions(values, new Random(0), false);
    check(!custom.flares && custom.near);
    boolean slow = false, fast = false;
    for (int seed = 0; seed < 100; seed++) {
      CobaltOptions opts = new CobaltOptions(values, new Random(seed * 73), seed % 2 == 0);
      check(opts.palette >= 0 && opts.palette <= 2 && opts.density >= 0 && opts.density <= 2);
      slow |= opts.speed < 1;
      fast |= opts.speed > 1;
    }
    check(slow && fast);
    values[0] = "invalid";
    check(new CobaltOptions(values, new Random(5), false).palette == 0);
  }
}
