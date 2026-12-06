# Wrid 0.2.3.1 — Compile fix

- Fixed JavaFX API usage in font dropdown type-ahead: `lookupAll` is called on
  the Scene root node, because `Scene` itself does not expose `lookupAll`.

This is a small correction to Wrid 0.2.3. Copy the updated `src` folder into
your existing development branch and refresh the Gradle project in Eclipse.
