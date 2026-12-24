package krash220.xbob.game.api.math;

<% if (mc <= 190) { %>
import net.minecraft.util.math.Vec3f;
import net.minecraft.util.math.Vector4f;
<% } else if (mc == 193) { %>
import org.joml.Vector3f;
import org.joml.Vector4f;

import net.minecraft.util.math.RotationAxis;
<% } else { %>
import org.joml.Vector3f;
import org.joml.Vector4f;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.util.math.RotationAxis;
<% } %>

public class MatrixStack {

    public final net.minecraft.client.util.math.MatrixStack mat;

    public MatrixStack() {
        this.mat = new net.minecraft.client.util.math.MatrixStack();
    }

    public MatrixStack(net.minecraft.client.util.math.MatrixStack mat) {
        this.mat = mat;
    }

    public void push() {
        this.mat.push();
<% if (mc >= 200) { %>
        RenderSystem.applyModelViewMatrix();
<% } %>
    }

    public void pop() {
        this.mat.pop();
<% if (mc >= 200) { %>
        RenderSystem.applyModelViewMatrix();
<% } %>
    }

    public void translate(double x, double y, double z) {
        this.mat.translate(x, y, z);
    }

    public void rotate(float angle, float x, float y, float z) {
<% if (mc <= 190) { %>
        this.mat.multiply(new Vec3f(x, y, z).getDegreesQuaternion(angle));
<% } else { %>
        this.mat.multiply(RotationAxis.of(new Vector3f(x, y, z)).rotationDegrees(angle));
<% } %>
    }

    public void scale(float x, float y, float z) {
        this.mat.scale(x, y, z);
    }

    public void identity() {
<% if (mc <= 170) { %>
        this.mat.peek().getModel().loadIdentity();
<% } else if (mc == 190) { %>
        this.mat.peek().getPositionMatrix().loadIdentity();
<% } else { %>
        this.mat.peek().getPositionMatrix().identity();
<% } %>
    }

    public float[] multiplyVector(float x, float y, float z, float w) {
        Vector4f vec = new Vector4f(x, y, z, w);

<% if (mc <= 170) { %>
        vec.transform(this.mat.peek().getModel());
<% } else if (mc == 190) { %>
        vec.transform(this.mat.peek().getPositionMatrix());
<% } else { %>
        vec.mul(this.mat.peek().getPositionMatrix());
<% } %>

<% if (mc <= 190) { %>
        return new float[] {vec.getX(), vec.getY(), vec.getZ(), vec.getW()};
<% } else { %>
        return new float[] {vec.x, vec.y, vec.z, vec.w};
<% } %>
    }

    public void transformPoint(float x, float y, float z, float w, float[] out) {
        float[] res = multiplyVector(x, y, z, w);
        out[0] = res[0];
        out[1] = res[1];
        out[2] = res[2];
        out[3] = res[3];
    }
}
