# Overview

This repository creates an environment for minecraft making it so no original native dependencies are needed. However
the environment can also be used by other programs which use the same subset of opengl features as minecraft.

This is accompolished by having a custom implementation of the needed native dependencies, GLFW, OpenGL and STB.
The result is that the game becomes very easy to port to different platforms / rendering backends. All that is necessary
is for the platform to implement the micro rendering interface. There are some things which won't function
like sound however this is not required to work for the game to function. Although there is no reason why it can't be
made to work.

The rendering interface is designed in an async manner which means that the implementation can be ran on a different
thread to the game. The reference implementation does this, it also works with multiple frames in flight, however
the get texture command is synchronized and will cause a temporary stall although this almost never happens.

There is a reference implementation of the micro rendering interface and it seems to be about 50% faster than the base
vanilla game at 16 render distance, although it is using newer opengl features than the base game. 

It's possible to have a null implementation which just no-ops the rendering, which may be useful for headless
environments.

Implementing your own implementation of the rendering interface can be done in either java or native code. Implementing
the interface is fairly simple as its very resistent to crashing as the game logic is completely decoupled from the 
render logic.

This project was made for 1.17 as it was the first version using modern opengl. However there is the possibility of making
it work on the newer versions with slight tweaks. 

# Running

Running the install maven task for opengl micro renderer, will create a zip file with the artifact and its dependencies.
The zip can then be unzipped and ran using jdk 17 with the command java -jar engineless-renderer.jar <lib-name>. The 
lib-name argument can be provided if there is a native implementation of the micro rendering interface. If its not 
present the reference opengl implementation will be used. Note the lib name does not need the os specific extension.

# Micro Rendering Implementations

This project contains a reference opengl implementation, which uses opengl 3.2, and 4.5 when possible.

https://github.com/boredhuman/D3D11-MRI implements the interface as a composite with the reference implementation.
So provide the built library as an argument for the engineless-renderer.

# Disclaimer

This codebase contains no minecraft source code or files.