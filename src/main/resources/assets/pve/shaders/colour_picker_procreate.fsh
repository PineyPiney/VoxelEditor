#version 150

#define IR 0.29
#define MR 0.34
#define OR 0.5

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <pve:hsv_conversion.glsl>

in vec2 texCoord0;

out vec4 fragColor;

vec2 getSatAndVal(vec2 fromCentre){
	float angle = mod(atan(fromCentre.y, fromCentre.x), 1.57079632679);
	float div = (angle < 0.78539816339 ? cos(angle) : cos(1.57079632679 - angle)) * 2 * IR;
	return vec2(0.5) + (fromCentre / div);
}

vec2 getPosition(float sat, float val){
	vec2 centered = vec2(sat - 0.5, val - 0.5);
	float angle = mod(atan(centered.y, centered.x), 1.57079632679);
	float mult = (angle < 0.78539816339 ? cos(angle) : cos(1.57079632679 - angle)) * 2 * IR;
	return centered * mult;
}

void main() {
	vec2 fromCentre = vec2(texCoord0.x - 0.5, 0.5 - texCoord0.y);
	float radius = length(fromCentre);

	vec3 colour = vec3(0.0);
	if(radius <= MR){
		// Get position of mouse and constrain it within inner circle
		vec2 mouse = vec2(MouseX, MouseY);
		float mouseD = length(mouse);
		if(mouseD > IR)
		mouse = mouse * IR / mouseD;

		// Get distasnce of fragment from selected SatVal
		float svDistance = distance(fromCentre, mouse);

		// Render circle of inner colour
		if(svDistance <= 0.025) {
			vec2 satVal = getSatAndVal(mouse);
			colour = hsvToRgb(Hue, satVal.x, satVal.y);
		}
		// White outline
		else if(svDistance <= 0.03) colour = vec3(1.0);
		// The rest of the SatVal selector
		else if(radius < IR) {
			vec2 satVal = getSatAndVal(fromCentre);
			colour = hsvToRgb(Hue, satVal.x, satVal.y);
		}
		else discard;
	}
	else if(radius <= OR){
		// Get distance of fragment from selected hue
		vec2 selectedHuePos = vec2(cos(Hue * 6.28318530718) * 0.42, sin(Hue * 6.28318530718) * 0.42);
		float trueHueDist = distance(fromCentre, selectedHuePos);

		switch(drawCircle(trueHueDist, 0.07, 0.075, vec3(1.0), colour)){
			case 1: colour = hsvToRgb(Hue, 1.0, 1.0); break;
			case 0:
			float hue = atan(fromCentre.y, fromCentre.x) * 0.159154943092;
			while(hue < 0) hue = hue + 1;
			colour = hsvToRgb(hue, 1.0, 1.0);
		}
	}

	else discard;

	fragColor = vec4(colour, 1.0) * ColorModulator;
}