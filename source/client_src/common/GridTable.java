package common;

import base.DCanvas;
import means.DebugFrame;

public class GridTable extends GridLayout {
  private GridCell[][] s_grid_layout_array;
  private short s_grid_row;
  private short s_grid_col;
  private short s_top_x;
  private short s_top_y;
  private short s_grid_w;
  private short s_grid_h;
  private short s_cell_w;
  private short s_cell_h;
  private short[] s_row_percent;
  private short[] s_col_percent;

  public GridTable(short x, short y, short w, short h, short row, short col, short[] percentRow, short[] percentCol) {
    this.initGridData(x, y, w, h, row, col, percentRow, percentCol);
    this.initGridTable();
    int totlerow = 0;
    int totlelist = 0;
    int i;
    for (i = 0; i < this.s_row_percent.length; ++i) {
      totlerow += this.s_row_percent[i];
    }
    for (i = 0; i < this.s_col_percent.length; ++i) {
      totlelist += this.s_col_percent[i];
    }
    if (totlerow > 100) {
      DebugFrame.getInstance().logIn("Warning!!! Đi tỉ lệ phần trăm tăng theo cấp số cộng lớn hơn 100");
    }
    if (totlelist > 100) {
      DebugFrame.getInstance().logIn("Warning!!! Liệt tỉ lệ phần trăm tăng theo cấp số cộng lớn hơn 100");
    }
  }

  public void addGrid(GridCell grid, int row, int col) {
    if (this.s_grid_layout_array != null) {
      if (this.s_grid_layout_array[row][col].getComposite() != null) {
        DebugFrame.getInstance().logIn("Warning!!! Nên Cell Bên trong đã tồn tại một cái Table, đem bị thay thế, như cần khảm bộ, mời thay đổi đến tầng dưới chót nhất bảng biểu!");
      }
      this.s_grid_layout_array[row][col] = grid;
    }
  }

  public void removeGrid(int row, int col) {
    if (this.s_grid_layout_array != null) {
      if (this.s_grid_layout_array[row][col].getComposite() != null) {
        short x = (short)(this.s_top_x + col * this.s_grid_w);
        short y = (short)(this.s_top_y + row * this.s_grid_h);
        short w = this.s_grid_w;
        short h = this.s_grid_h;
        this.s_grid_layout_array[row][col] = new GridCell(x, y, w, h);
      } else {
        DebugFrame.getInstance().logIn("Warning!!! Nên Cell Bên trong không tồn tại Table, xem nhẹ nên xóa bỏ thao tác!");
      }
    }
  }

  public int getCellIndex(int row, int col) {--row; --col;
    return row * (this.s_grid_col - 1) + row % this.s_grid_row + col % this.s_grid_col;
  }

  public GridCell getGrid(int row, int col) {
    return this.s_grid_layout_array[row][col];
  }

  public GridCell getCell(int row, int col) {
    return this.s_grid_layout_array[row - 1][col - 1];
  }

  public short[] getMultiCellRect(int startRow, int rowNum, int startCol, int colNum) {
    short[] clip = new short[] {
      this.getCell(startRow, startCol).getCellX(),
      this.getCell(startRow, startCol).getCellY(),
      0,
      0
    };
    clip[2] = (short)(this.getCell(startRow, startCol + colNum - 1).getCellX() + this.getCell(startRow, startCol + colNum - 1).getCellW() - clip[0]);
    clip[3] = (short)(this.getCell(startRow + rowNum - 1, startCol).getCellY() + this.getCell(startRow + rowNum - 1, startCol).getCellH() - clip[1]);
    return clip;
  }

  public GridLayout getComponent(int row, int col) {
    return this.s_grid_layout_array[row][col];
  }

  private void initGridData(short x, short y, short w, short h, short row, short col, short[] percentRow, short[] percentCol) {
    this.s_grid_row = row;
    this.s_grid_col = col;
    this.s_top_x = x;
    this.s_top_y = y;
    this.s_grid_w = w;
    this.s_grid_h = h;
    this.s_cell_w = (short)(this.s_grid_w / this.s_grid_col);
    this.s_cell_h = (short)(this.s_grid_h / this.s_grid_row);
    int r;
    if (percentRow == null) {
      percentRow = new short[this.s_grid_row];
      for (r = 0; r < this.s_grid_row; ++r) {
        percentRow[r] = this.s_cell_h;
      }
    }
    if (percentCol == null) {
      percentCol = new short[this.s_grid_col];
      for (r = 0; r < this.s_grid_col; ++r) {
        percentCol[r] = this.s_cell_w;
      }
    }
    this.s_row_percent = percentRow;
    this.s_col_percent = percentCol;
  }

  private void initGridTable() {
    this.s_grid_layout_array = new GridCell[this.s_grid_row][this.s_grid_col];
    short stop_buff_x = this.s_top_x;
    for (int rowIndex = 0; rowIndex < this.s_grid_row; ++rowIndex) {
      short h = (short)(this.s_row_percent[rowIndex] * this.s_grid_h / 100);
      short y = this.s_top_y;
      this.s_top_y += h;
      for (int colIndex = 0; colIndex < this.s_grid_col; ++colIndex) {
        short w = (short)(this.s_col_percent[colIndex] * this.s_grid_w / 100);
        short x = stop_buff_x;
        stop_buff_x += w;
        this.s_grid_layout_array[rowIndex][colIndex] = new GridCell(x, y, w, h);
        DCanvas.gameG.setColor(65298);
        if (Pram.BLN_SHOW_BORDER) {
          DCanvas.gameG.setColor(65298);
          DCanvas.gameG.drawRect(x, y, w, h);
        }
      }
      stop_buff_x = this.s_top_x;
    }
  }

  public GridLayout getComposite() {
    return this;
  }
}