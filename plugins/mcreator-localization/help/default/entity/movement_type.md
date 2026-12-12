This parameter defines how the entity moves and finds its path.

* **Ground** - the entity walks on land, like most entities.
* **Water** - the entity swims, like fish. It gets a water navigator and motion controller, and the world spawner is allowed to spawn it in fluids.
* **Water and land** - the entity swims in water and also walks and finds paths on land, like the Drowned.
* **Flying** - the entity flies, like a Bee. Gravity does not pull it down and it does not take fall damage.

You still need AI tasks to make the entity move.