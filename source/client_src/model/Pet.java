package model;

import java.util.Random;
import javax.microedition.lcdui.Graphics;
import javax.microedition.lcdui.Image;
import means.ImageManager;

public class Pet {

  public Image imgDrawPet;
  public short shtImgWidth;
  public short shtImgHeight;
  public short shtDrawX;
  public short shtDrawY;
  public byte bytDrawType;
  public byte bytDrawReflect;
  private int bytFrameIndex;
  private byte bytPetNowStep;
  private byte bytPetMaxStep;
  private static Pet pet;
  //name
  public short shtDrawNameX;
  public short shtDrawNameY;

  public Pet() {
    pet = this;
  }

  public static Pet getInstance() {
    return pet;
  }

  public void clear() {
    pet = null;
  }

  public void setPetFlash(short _id) {
    this.bytFrameIndex = 0;
    this.imgDrawPet = ImageManager.CreateImage(String.valueOf(_id), "pet");
    this.shtImgWidth = (short) this.imgDrawPet.getWidth();
    this.shtImgHeight = (short) this.imgDrawPet.getHeight();
    this.randomStep();
  }

  private void randomStep() {
    this.bytPetNowStep = 0;
    this.bytPetMaxStep = (byte) Math.abs((new Random()).nextInt() % 3 + 1);
    this.bytDrawType = (byte) Math.abs((new Random()).nextInt() % 3);
    this.bytDrawReflect = (byte)(Math.abs((new Random()).nextInt() % 4) <= 1 ? 0 : 2);
  }

  public void logicPetFlash() {++this.bytFrameIndex;
    if (this.bytFrameIndex > 6) {
      this.bytFrameIndex = 0; ++this.bytPetNowStep;
      if (this.bytPetNowStep >= this.bytPetMaxStep) {
        this.randomStep();
      }
    }
  }

  public void drawPetFlash(Graphics g) {}
}