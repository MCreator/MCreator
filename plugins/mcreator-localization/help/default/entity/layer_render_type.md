This parameter defines how the layer texture is rendered on top of the entity.

* **Normal** - the layer is rendered like the entity's own texture.
* **Glowing** - brighter texture areas glow in the dark, like spider eyes. Black areas are invisible.
* **Full-bright** - the layer is always fully lit, ignoring the light level around the entity.
* **Translucent** - semi-transparent texture pixels are rendered semi-transparent.
* **Translucent (hide back faces)** - same as Translucent, but faces pointing away from the camera are not rendered.
* **Translucent glowing** - translucent layer that glows in the dark.
* **Translucent full-bright** - translucent layer that is always fully lit.

Translucent render types can additionally set the opacity of the whole layer.