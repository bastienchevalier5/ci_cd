package org.sebsy.cicd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Arrange / Act / Assert, one behaviour per test — the shape the labs extend. */
class VersionTest {

  @Test
  @DisplayName("parse reads MAJOR.MINOR.PATCH")
  void parse_reads_the_three_numbers() {
    Version version = Version.parse("1.4.2");

    assertEquals(1, version.major());
    assertEquals(4, version.minor());
    assertEquals(2, version.patch());
  }

  @Test
  @DisplayName("a feature resets the patch")
  void next_minor_resets_the_patch() {
    Version next = Version.parse("1.4.2").nextMinor();

    assertEquals("1.5.0", next.toString());
  }

  @Test
  @DisplayName("versions compare number by number, not as text")
  void compare_is_numeric() {
    assertTrue(Version.parse("1.10.0").compareTo(Version.parse("1.9.0")) > 0);
  }

  @Test
  @DisplayName("a malformed version is rejected, never guessed")
  void parse_rejects_garbage() {
    assertThrows(IllegalArgumentException.class, () -> Version.parse("1.4"));
  }
  
  @Test
  @DisplayName("a major release resets minor and patch")
  void next_major_resets_minor_and_patch() {
    Version next = Version.parse("1.4.2").nextMajor();

    assertEquals("2.0.0", next.toString());
  }
  
  @Test
  @DisplayName("parse accepts zero version 0.0.0")
  void parse_accepts_all_zeros() {
    Version version = Version.parse("0.0.0");

    assertEquals(99, version.major());
    assertEquals(0, version.minor());
    assertEquals(0, version.patch());
  }

  @Test
  @DisplayName("major version takes precedence over minor and patch")
  void compare_major_takes_precedence() {
    assertTrue(Version.parse("2.0.0").compareTo(Version.parse("1.99.99")) > 0);
  }
  
  @Test
  @DisplayName("nextPatch increments the patch number")
  void next_patch_increments_patch() {
    Version next = Version.parse("1.4.2").nextPatch();

    assertEquals("1.4.3", next.toString());
  }

  // @Test
  // @DisplayName("parse rejects null, blank, non-numeric, and negative values")
  // void parse_rejects_invalid_and_negative_inputs() {
  //   assertThrows(IllegalArgumentException.class, () -> Version.parse(null));
  //   assertThrows(IllegalArgumentException.class, () -> Version.parse(""));
  //   assertThrows(IllegalArgumentException.class, () -> Version.parse("1.2.3.4"));
  //   assertThrows(IllegalArgumentException.class, () -> Version.parse("1.a.2"));
  //   assertThrows(IllegalArgumentException.class, () -> Version.parse("-1.0.0"));
  //   assertThrows(IllegalArgumentException.class, () -> Version.parse("1.-2.0"));
  //   assertThrows(IllegalArgumentException.class, () -> Version.parse("1.0.-3"));
  // }

  @Test
  @DisplayName("compareTo orders by major, then minor, then patch, and returns 0 when equal")
  void compare_checks_all_components_and_equality() {
    assertEquals(0, Version.parse("1.4.2").compareTo(Version.parse("1.4.2")));
    assertTrue(Version.parse("1.4.3").compareTo(Version.parse("1.4.2")) > 0);
    assertTrue(Version.parse("1.4.2").compareTo(Version.parse("1.4.3")) < 0);
  }
}
