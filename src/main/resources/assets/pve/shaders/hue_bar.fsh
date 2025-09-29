#version 150

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <pve:hsv_conversion.glsl>

in vec2 texCoord0;
in float aspectRatio;
flat in int typeData;

out vec4 fragColor;

void main() {

	vec2 pos = aspectRatio >= 1.0 ? vec2(texCoord0.x * aspectRatio, texCoord0.y) : vec2(texCoord0.y * aspectRatio, texCoord0.x);

	if(
	(pos.x < 0.5 && length(vec2(pos.x - 0.5, pos.y - 0.5)) > 0.5) ||
	(pos.x > aspectRatio - 0.5 && length(vec2(pos.x + 0.5 - aspectRatio, pos.y - 0.5)) > 0.5)
	) discard;

	vec3 colour;
	float x = aspectRatio >= 1.0 ? texCoord0.x : texCoord0.y;
	vec3 selectedColour = hsvToRgb(Hue, Sat, Val);

	vec2 sliderPos = vec2(0.0);
	vec3 sliderSelectedColour, sliderPosColour;
	switch (typeData){
		case 0:
			sliderPos = vec2(Hue * aspectRatio, 0.5);
			sliderSelectedColour = hsvToRgb(Hue, 1.0, 1.0);
			sliderPosColour = hsvToRgb(x, 1.0, 1.0);
//				float dist = distance(pos, vec2(Hue * aspectRatio, 0.5));
//				switch(drawCircle(dist, 0.4, 0.45, vec3(1.0), colour)){
//					case 1: colour = hsvToRgb(Hue, 1.0, 1.0); break;
//					case 0: colour = hsvToRgb(x, 1.0, 1.0);
//				}
			break;
		case 1:
//				float dist = distance(pos, vec2(Sat * aspectRatio, 0.5));
//				switch(drawCircle(dist, 0.4, 0.45, vec3(1.0), colour)){
//					case 1: colour = selectedColour; break;
//					case 0: colour = hsvToRgb(Hue, x, Val);
//				}
			sliderPos = vec2(Sat * aspectRatio, 0.5);
			sliderSelectedColour = selectedColour;
			sliderPosColour = hsvToRgb(Hue, x, Val);
			break;
		case 2:
			sliderPos = vec2(Val * aspectRatio, 0.5);
			sliderSelectedColour = selectedColour;
			sliderPosColour = hsvToRgb(Hue, Sat, x);
			break;
		case 3:
			sliderPos = vec2(selectedColour.r * aspectRatio, 0.5);
			sliderSelectedColour = selectedColour;
			sliderPosColour = vec3(x, selectedColour.g, selectedColour.b);
			break;
		case 4:
			sliderPos = vec2(selectedColour.g * aspectRatio, 0.5);
			sliderSelectedColour = selectedColour;
			sliderPosColour = vec3(selectedColour.r, x, selectedColour.b);
			break;
		case 5:
			sliderPos = vec2(selectedColour.b * aspectRatio, 0.5);
			sliderSelectedColour = selectedColour;
			sliderPosColour = vec3(selectedColour.r, selectedColour.g, x);
			break;

		default: colour = vec3(0.0);
	}
	if(sliderPos.y == 0.5){
		float dist = distance(pos, sliderPos);
		switch (drawCircle(dist, 0.4, 0.45, vec3(1.0), colour)){
			case 1: colour = sliderSelectedColour; break;
			case 0: colour = sliderPosColour;
		}
	}

	fragColor = vec4(colour, 1.0) * ColorModulator;
}