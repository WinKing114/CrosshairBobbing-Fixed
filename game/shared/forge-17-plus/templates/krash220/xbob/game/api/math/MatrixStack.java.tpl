package krash220.xbob.game.api.math;

<% if (mc in [193, 202]) { %>
import org.joml.Vector3f;
import org.joml.Vector4f;

<% } else if (mc == 200) { %>
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector4f;

<% } %>
import com.mojang.blaze3d.vertex.PoseStack;
<% if (mc <= 190) { %>
import com.mojang.math.Vector3f;
import com.mojang.math.Vector4f;
<% } else if (mc in [193, 202]) { %>
import com.mojang.math.Axis;
<% } %>

public class MatrixStack {

<% if (mc != 200) { %>
    public final PoseStack mat;
<% } else { %>
    public PoseStack mat;

    private final Vector3f scratchAxis = new Vector3f();
    private final Quaternionf scratchQuat = new Quaternionf();
    private final Vector4f scratchVec = new Vector4f();
    private final float[] scratchOut = new float[4];
<% } %>

    public MatrixStack() {
        this.mat = new PoseStack();
    }

    public MatrixStack(PoseStack mat) {
        this.mat = mat;
<% if (mc == 200) { %>
    }

    public MatrixStack rebind(PoseStack mat) {
        this.mat = mat;
        return this;
<% } %>
    }

    public void push() {
        this.mat.pushPose();
    }

    public void pop() {
        this.mat.popPose();
    }

    public void translate(double x, double y, double z) {
        this.mat.translate(x, y, z);
    }

    public void rotate(float angle, float x, float y, float z) {
<% if (mc <= 190) { %>
        this.mat.mulPose(new Vector3f(x, y, z).rotationDegrees(angle));
<% } else if (mc in [193, 202]) { %>
        this.mat.mulPose(Axis.of(new Vector3f(x, y, z)).rotationDegrees(angle));
<% } else { %>
        this.scratchAxis.set(x, y, z);
        this.scratchQuat.fromAxisAngleDeg(this.scratchAxis, angle);
        this.mat.mulPose(this.scratchQuat);
<% } %>
    }

    public void scale(float x, float y, float z) {
        this.mat.scale(x, y, z);
    }

    public void identity() {
<% if (mc <= 190) { %>
        this.mat.last().pose().setIdentity();
<% } else { %>
        this.mat.last().pose().identity();
<% } %>
    }

    public float[] multiplyVector(float x, float y, float z, float w) {
<% if (mc <= 190) { %>
        Vector4f vec = new Vector4f(x, y, z, w);

        vec.transform(this.mat.last().pose());

        return new float[] {vec.x(), vec.y(), vec.z(), vec.w()};
<% } else if (mc in [193, 202]) { %>
        Vector4f vec = new Vector4f(x, y, z, w);

        vec.mul(this.mat.last().pose());

        return new float[] {vec.x(), vec.y(), vec.z(), vec.w()};
<% } else { %>
        this.transformPoint(x, y, z, w, this.scratchOut);
        return new float[] {this.scratchOut[0], this.scratchOut[1], this.scratchOut[2], this.scratchOut[3]};
<% } %>
    }

<% if (mc != 200) { %>
    public void transformPoint(float x, float y, float z, float w, float[] out) {
        float[] res = multiplyVector(x, y, z, w);
        out[0] = res[0];
        out[1] = res[1];
        out[2] = res[2];
        out[3] = res[3];
<% } else { %>
    public void transformPoint(float x, float y, float z, float w, float[] out4) {
        this.scratchVec.set(x, y, z, w);
        this.scratchVec.mul(this.mat.last().pose());
        out4[0] = this.scratchVec.x();
        out4[1] = this.scratchVec.y();
        out4[2] = this.scratchVec.z();
        out4[3] = this.scratchVec.w();
<% } %>
    }
}
