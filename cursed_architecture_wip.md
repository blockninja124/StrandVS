![diagram](cursed_architecture_wip.webp)

So, why is my networking architecture so schizophrenic?

1. I want to store all the splines in a central location (SplineStorage) so that ships can just query that instead of locating nearby blocks
2. I don't want to nuke the client with a GB-sized nbt packet for the entire Spline Storage (so each block syncs its own Bezier curve)
3. With each block owning its own bezier curve, its easier for the client to edit them (I think? idk I haven't thought it through)

TODO:
1. The client -> server communication for updating the bezier curve control points
2. Make the bezier curve in one block update the other blocks in the spline so that its continuous
3. Does SplineStorage actually need to be serialized or can it be rebuilt as each block loads in
