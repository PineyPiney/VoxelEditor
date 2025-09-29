#version 150

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec2 UV0;
in ivec2 UV1;

out vec2 texCoord0;
out float aspectRatio;
flat out int typeData;

void main() {
	gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);

	texCoord0 = UV0;
	int overlayX = UV1.x & 0xffff;
	int overlayY = UV1.y & 0xffff;
	aspectRatio = float(overlayX & 0xfff) / float(overlayY & 0xfff);
	typeData = (overlayX >> 12) & 0xf;
}