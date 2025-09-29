#version 150

layout(std140) uniform Selections {
	float MouseX;
	float MouseY;
	float Hue;
	float Sat;
	float Val;
};

vec3 hsvToRgb(float h, float s, float v){
	float r, g, b;

	int i = int(floor(h * 6));
	float f = h * 6 - i;
	float p = v * (1 - s);
	float q = v * (1 - f * s);
	float t = v * (1 - (1 - f) * s);

	int c = int(mod(i, 6));

	switch(c){
		case 0: r = v; g = t; b = p; break;
		case 1: r = q; g = v; b = p; break;
		case 2: r = p; g = v; b = t; break;
		case 3: r = p; g = q; b = v; break;
		case 4: r = t; g = p; b = v; break;
		case 5: r = v; g = p; b = q; break;
	}

	return vec3(r, g, b);
}

int drawCircle(float dist, float radius, float outerRadius, vec3 outlineColour, out vec3 colour){
	if(dist < radius) return 1;
	else if(dist < outerRadius){
		colour = outlineColour;
		return 2;
	}
	else return 0;
}