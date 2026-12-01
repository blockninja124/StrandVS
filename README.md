## StrandVS
_Aka BezierVS_

My personal utility library for Valkyrien Skies where I can put all the stuff that doesn't fit elsewhere

> This project was forked from the VS addon template (Kotlin, Multiloader) which can be found [here](https://github.com/ValkyrienSkies/Valkyrien-Skies-Addon-Template)


### Strandbeest content

First, this mod adds a command `/strand`.

It can be used to create shipified-sticks of a certain length, which also support decimal length using a joint in the middle of the stick.

It can also be used to make cogs, given a radius and a teeth count. It will joint them together into a cog shape and disable collisions.

### Spline content

Second, this mod functions as a library/testbed for moving VS ships along a Spline made up of cubic Bezier curves.

Eventually that may be split off into a full content mod for roller coasters and such, but for now its a WIP experiment.

How to test the splines right now:
1. Join a world
2. Teleport to (0, 64, 0)
3. Untangle the yellow control points (they all spawn ontop of each other because I'm lazy)
4. Arrange the control points into the track you desire:
    1. Yellow are the control points on a bezier boundary or the start/end of the spline
    2. Orange are the control points for the curve at the yellow control points
    3. Red are the control points for the "up" vector at a position, e.g. for tilted track or upside down loops
5. `/bezier ship @v[]` to attach all ships to the spline
6. Move the ships within 2 blocks of any point on the spline

Note: The spline currently doesn't persist between world reloads