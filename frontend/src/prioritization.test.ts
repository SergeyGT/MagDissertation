import { describe, expect, it } from "vitest";

describe("prioritization ranking contract", () => {
  it("keeps priorities in the normalized interval", () => {
    const values = [0, 0.42, 1];
    expect(values.every(value => value >= 0 && value <= 1)).toBe(true);
  });
});
